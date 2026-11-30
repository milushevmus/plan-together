import asyncio
import json
import unittest

import httpx

from app.main import create_app
from app.groq_provider import GroqProvider
from app.models import PersonaliseRequest
from app.providers import FakeProvider
from app.service import personalise


def request():
    return PersonaliseRequest.model_validate({
        "version": 1,
        "participants": [{"interests": ["PHOTOGRAPHY"]}, {"interests": ["OUTDOORS"]}],
        "candidates": [{"id": "photo-walk", "minutes": 45, "costCents": 0,
                        "currency": "EUR", "setting": "OUTDOORS", "intensity": "LIGHT",
                        "interests": ["PHOTOGRAPHY", "OUTDOORS"], "categories": ["WALKING"]},
                       {"id": "paper-games", "minutes": 20, "costCents": 0,
                        "currency": "EUR", "setting": "INDOORS", "intensity": "GENTLE",
                        "interests": ["GAMES"], "categories": ["GAMES"]}]})


class RawProvider(FakeProvider):
    def __init__(self, raw):
        self.raw = raw

    async def generate(self, _request):
        return self.raw


class PersonalisationTests(unittest.IsolatedAsyncioTestCase):
    async def test_valid_demo_preserves_ids_and_supported_matches(self):
        result = await personalise(request(), FakeProvider())
        self.assertEqual(result.source, "DEMO")
        self.assertIsNone(result.model)
        self.assertEqual([c.id for c in result.choices], ["photo-walk", "paper-games"])
        self.assertEqual(result.choices[0].focus, ["PHOTOGRAPHY", "OUTDOORS"])
        self.assertEqual(result.choices[1].focus, [None, None])
        self.assertEqual(result, await personalise(request(), FakeProvider()))

    async def test_conflicts_unapproved_content_and_incomplete_ids_fall_back(self):
        valid = json.loads(await FakeProvider().generate(request()))
        cases = []
        for field, value in [("minutes", 999), ("costCents", 1), ("currency", "USD"),
                             ("steps", ["Buy tickets"]), ("description", "Visit an invented venue"),
                             ("framing", "UNAPPROVED"), ("focus", ["FOOD", "OUTDOORS"]),
                             ("focus", [None, "OUTDOORS"]), ("id", "unknown")]:
            changed = json.loads(json.dumps(valid))
            changed["choices"][0][field] = value
            cases.append(changed)
        cases.extend([{"choices": valid["choices"][:1]},
                      {"choices": [valid["choices"][0]] * 2},
                      {"choices": list(reversed(valid["choices"]))}])
        for output in cases:
            with self.subTest(output=output):
                result = await personalise(request(), RawProvider(json.dumps(output)))
                self.assertEqual((result.source, result.reason, result.choices),
                                 ("CURATED_FALLBACK", "invalid_output", []))

    async def test_malformed_output_falls_back(self):
        for raw in ["not json", "null", "[]", '{"choices": "wrong"}']:
            with self.subTest(raw=raw):
                result = await personalise(request(), RawProvider(raw))
                self.assertEqual(result.reason, "invalid_output")
                self.assertEqual(result.choices, [])

    async def test_failures_timeout_rate_limit_and_cancellation(self):
        for mode, reason in [("failure", "provider_unavailable"), ("timeout", "timeout"),
                             ("rate_limit", "rate_limit")]:
            with self.subTest(mode=mode):
                result = await personalise(request(), FakeProvider(mode), timeout=0.01)
                self.assertEqual((result.source, result.reason, result.choices),
                                 ("CURATED_FALLBACK", reason, []))
        task = asyncio.create_task(personalise(request(), FakeProvider("timeout")))
        await asyncio.sleep(0)
        task.cancel()
        with self.assertRaises(asyncio.CancelledError):
            await task

    async def test_http_boundary_rejects_private_or_invalid_requests_without_echo(self):
        # One focused endpoint case ensures validation/fallback is actually wired.
        async with httpx.AsyncClient(transport=httpx.ASGITransport(app=create_app(FakeProvider("invalid"))),
                                     base_url="http://test") as client:
            result = await client.post("/v1/personalise", json=request().model_dump())
            self.assertEqual(result.status_code, 200)
            self.assertEqual(result.json()["reason"], "invalid_output")
            body = request().model_dump()
            body["privateSelections"] = ["must-not-echo"]
            invalid = await client.post("/v1/personalise", json=body)
            self.assertEqual(invalid.status_code, 422)
            self.assertNotIn("must-not-echo", invalid.text)

    async def test_groq_adapter_maps_synthetic_http_results_without_false_success(self):
        # Mocked HTTP only: these are not live Groq examples. This guards the
        # adapter's rate-limit/timeout mapping and prevents labelling truncation live.
        content = await FakeProvider().generate(request())
        envelope = {"model": "test-model", "choices": [
            {"finish_reason": "stop", "message": {"content": content}}]}
        cases = [(200, envelope, "LIVE_AI", None),
                 (429, {}, "CURATED_FALLBACK", "rate_limit"),
                 (401, {}, "CURATED_FALLBACK", "provider_unavailable"),
                 (503, {}, "CURATED_FALLBACK", "provider_unavailable"),
                 (200, {"model": "other", "choices": envelope["choices"]}, "CURATED_FALLBACK", "invalid_output"),
                 (200, {"model": "test-model", "choices": [{"finish_reason": "length", "message": {"content": content}}]},
                  "CURATED_FALLBACK", "invalid_output"),
                 (200, {}, "CURATED_FALLBACK", "invalid_output")]
        for status, payload, source, reason in cases:
            with self.subTest(status=status, expected=reason):
                transport = httpx.MockTransport(lambda _r: httpx.Response(status, json=payload))
                result = await personalise(request(), GroqProvider("test-placeholder", "test-model", transport))
                self.assertEqual((result.source, result.reason), (source, reason))
        def timed_out(_request):
            raise httpx.ReadTimeout("Synthetic timeout")
        result = await personalise(request(), GroqProvider("test-placeholder", "test-model", httpx.MockTransport(timed_out)))
        self.assertEqual(result.reason, "timeout")
        missing = await personalise(request(), GroqProvider("", ""))
        self.assertEqual(missing.reason, "provider_unavailable")

    async def test_gpt_oss_reserves_completion_tokens_for_reasoning(self):
        model = "openai/gpt-oss-20b"
        content = await FakeProvider().generate(request())

        def complete(http_request):
            payload = json.loads(http_request.content)
            self.assertEqual(payload["reasoning_effort"], "low")
            self.assertFalse(payload["include_reasoning"])
            self.assertEqual(payload["max_completion_tokens"], 1024)
            return httpx.Response(200, json={"model": model, "choices": [
                {"finish_reason": "stop", "message": {"content": content}}]})

        provider = GroqProvider("test-placeholder", model, httpx.MockTransport(complete))
        self.assertEqual(await provider.generate(request()), content)

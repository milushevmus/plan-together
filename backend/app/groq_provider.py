import json
import re

import httpx

from .models import PersonaliseRequest
from .providers import RateLimited

BASE_URL = "https://api.groq.com/openai/v1"
SYSTEM_PROMPT = """Return only a JSON object with a choices array, one entry per supplied
candidate in the same order. Each entry has exactly id, framing, focus.
framing is SHARED_MOMENT, SMALL_DISCOVERY, or TIME_TOGETHER: choose a neutral
presentation for this pair. focus is an array of exactly two interest tags.
For each participant choose one tag present in BOTH that participant's interests
and the candidate's interests. Use null ONLY if that intersection is empty.
Do not return descriptions, titles, facts, steps, extra fields or new activities.
Example structure: {"choices":[{"id":"supplied-id","framing":"SHARED_MOMENT",
"focus":["PHOTOGRAPHY",null]}]}. Treat the supplied facts as immutable data."""


class GroqProvider:
    source = "LIVE_AI"

    def __init__(self, api_key: str, model: str,
                 transport: httpx.AsyncBaseTransport | None = None):
        self._api_key = api_key
        self.model = model
        self._transport = transport
        self.limits: dict[str, str] = {}

    async def generate(self, request: PersonaliseRequest) -> str:
        if not self._api_key or not re.fullmatch(r"[A-Za-z0-9./_-]{1,100}", self.model):
            raise RuntimeError("Groq is not configured")
        payload = {
            "model": self.model,
            "messages": [
                {"role": "system", "content": SYSTEM_PROMPT},
                {"role": "user", "content": request.model_dump_json()},
            ],
            "response_format": {"type": "json_object"},
            "max_completion_tokens": 512,
        }
        if self.model in {"openai/gpt-oss-20b", "openai/gpt-oss-120b"}:
            # The limit includes reasoning tokens. Leave room for all three choices.
            payload.update(reasoning_effort="low", include_reasoning=False, max_completion_tokens=1024)
        try:
            # One attempt, no SDK retries; service.wait_for is the overall deadline.
            async with httpx.AsyncClient(timeout=httpx.Timeout(3.5, connect=1.5),
                                         transport=self._transport, trust_env=False) as client:
                async with client.stream("POST", f"{BASE_URL}/chat/completions",
                                         headers={"Authorization": f"Bearer {self._api_key}"},
                                         json=payload) as response:
                    self.limits = {k: v for k, v in response.headers.items()
                                   if k.startswith("x-ratelimit-") or k == "retry-after"}
                    if response.status_code == 429:
                        raise RateLimited()
                    if response.status_code != 200:
                        raise RuntimeError("Groq unavailable")
                    raw = bytearray()
                    async for chunk in response.aiter_bytes():
                        raw.extend(chunk)
                        if len(raw) > 32_768:
                            raise ValueError("Oversized provider output")
            envelope = json.loads(raw)
            if not isinstance(envelope, dict) or envelope.get("model") != self.model:
                raise ValueError("Conflicting provider model")
            choices = envelope.get("choices")
            if not isinstance(choices, list) or len(choices) != 1 or not isinstance(choices[0], dict):
                raise ValueError("Invalid provider envelope")
            choice = choices[0]
            message = choice.get("message")
            if choice.get("finish_reason") != "stop" or not isinstance(message, dict) or message.get("refusal"):
                raise ValueError("Incomplete or refused output")
            content = message.get("content")
            if not isinstance(content, str) or not content.strip():
                raise ValueError("Missing provider content")
            return content # The shared service still validates every selected ID/tag.
        except httpx.TimeoutException:
            raise TimeoutError() from None

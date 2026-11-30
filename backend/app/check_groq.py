"""Explicit live readiness probe. Reads only local environment, never prints keys."""
import asyncio
import json
import os

import httpx

from .groq_provider import BASE_URL, GroqProvider
from .models import PersonaliseRequest
from .service import personalise


async def main() -> int:
    key, model = os.getenv("GROQ_API_KEY", ""), os.getenv("GROQ_MODEL", "")
    if not key or not model:
        print("Live check blocked: configure GROQ_API_KEY and GROQ_MODEL locally; no request sent.")
        return 2
    try:
        async with httpx.AsyncClient(timeout=5, trust_env=False) as client:
            response = await client.get(f"{BASE_URL}/models", headers={"Authorization": f"Bearer {key}"})
            if response.status_code != 200:
                print(f"Model lookup failed (HTTP {response.status_code}); credentials/access unverified.")
                return 1
            available = {item["id"] for item in response.json()["data"]}
        if model not in available:
            print("Configured model is not in the account's current active-model response.")
            return 1
        provider = GroqProvider(key, model)
        request = PersonaliseRequest.model_validate({
            "version": 1, "participants": [{"interests": ["PHOTOGRAPHY"]}, {"interests": ["OUTDOORS"]}],
            "candidates": [
                {"id": "photo-walk", "minutes": 45, "costCents": 0,
                 "currency": "EUR", "setting": "OUTDOORS", "intensity": "LIGHT",
                 "interests": ["PHOTOGRAPHY", "OUTDOORS"], "categories": ["WALKING"]},
                {"id": "cloud-pause", "minutes": 15, "costCents": 0,
                 "currency": "EUR", "setting": "OUTDOORS", "intensity": "GENTLE",
                 "interests": ["OUTDOORS", "CONVERSATION"], "categories": ["CONVERSATION"]},
                {"id": "observation-game", "minutes": 30, "costCents": 0,
                 "currency": "EUR", "setting": "OUTDOORS", "intensity": "LIGHT",
                 "interests": ["CREATIVITY", "OUTDOORS", "GAMES"], "categories": ["WALKING", "GAMES"]},
            ],
        })
        result = await personalise(request, provider)
        print(json.dumps({"model": model, "source": result.source, "reason": result.reason,
                          "observed_rate_limit_headers": provider.limits}, indent=2))
        print("Headers expose request/day and token/minute windows; verify other account limits in Groq Console.")
        return 0 if result.source == "LIVE_AI" else 1
    except Exception:
        print("Live check failed; credentials/model/limits remain unverified. No error body was logged.")
        return 1


if __name__ == "__main__":
    raise SystemExit(asyncio.run(main()))

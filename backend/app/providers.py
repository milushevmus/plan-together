import asyncio
import json
from typing import Protocol

from .models import PersonaliseRequest


class RateLimited(Exception):
    pass


class Provider(Protocol):
    source: str
    model: str | None

    async def generate(self, request: PersonaliseRequest) -> str: ...


class FakeProvider:
    """Deterministic demo, with explicit local failure modes for walkthroughs."""

    source = "DEMO"
    model = None

    def __init__(self, mode: str = "success"):
        if mode not in {"success", "slow_success", "failure", "timeout", "rate_limit", "invalid"}:
            raise ValueError("Unknown FAKE_MODE")
        self.mode = mode

    async def generate(self, request: PersonaliseRequest) -> str:
        if self.mode == "failure":
            raise RuntimeError("Demo provider unavailable")
        if self.mode == "timeout":
            await asyncio.sleep(60)
        if self.mode == "slow_success":
            await asyncio.sleep(3)
        if self.mode == "rate_limit":
            raise RateLimited()
        if self.mode == "invalid":
            return '{"choices":[{"id":"invented-activity","steps":["Buy tickets"]}]}'
        frames = ["SHARED_MOMENT", "SMALL_DISCOVERY", "TIME_TOGETHER"]
        return json.dumps({"choices": [
            {"id": c.id, "framing": frames[sum(map(ord, c.id)) % len(frames)],
             "focus": [next(iter(sorted(set(c.interests) & set(p.interests))), None)
                       for p in request.participants]}
            for c in request.candidates
        ]})

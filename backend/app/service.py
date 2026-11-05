import asyncio

from pydantic import ValidationError

from .models import PersonaliseRequest, PersonaliseResponse, validate_output
from .providers import Provider, RateLimited


async def personalise(request: PersonaliseRequest, provider: Provider,
                      timeout: float = 4.0) -> PersonaliseResponse:
    try:
        raw = await asyncio.wait_for(provider.generate(request), timeout=timeout)
        choices = validate_output(raw, request)
        return PersonaliseResponse(source=provider.source, model=provider.model, choices=choices)
    except TimeoutError:
        reason = "timeout"
    except RateLimited:
        reason = "rate_limit"
    except (ValidationError, ValueError):
        reason = "invalid_output"
    except Exception:
        # Do not expose/log exception bodies: upstream errors may contain inputs/keys.
        reason = "provider_unavailable"
    return PersonaliseResponse(source="CURATED_FALLBACK", reason=reason, choices=[])

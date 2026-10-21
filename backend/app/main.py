import os

from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from .models import PersonaliseRequest, PersonaliseResponse
from .providers import FakeProvider, Provider
from .groq_provider import GroqProvider
from .service import personalise


def create_app(provider: Provider | None = None, timeout: float | None = None) -> FastAPI:
    app = FastAPI(title="Plan Together bounded personalisation", version="1.0.0")
    if provider is not None:
        selected = provider
    elif os.getenv("PERSONALISATION_PROVIDER", "fake") == "fake":
        selected = FakeProvider(os.getenv("FAKE_MODE", "success"))
    elif os.getenv("PERSONALISATION_PROVIDER") == "groq":
        selected = GroqProvider(os.getenv("GROQ_API_KEY", ""), os.getenv("GROQ_MODEL", ""))
    else:
        raise ValueError("PERSONALISATION_PROVIDER must be fake or groq")
    deadline = timeout if timeout is not None else float(os.getenv("PROVIDER_TIMEOUT_SECONDS", "4"))
    if not 0 < deadline <= 6:
        raise ValueError("Provider deadline must be between 0 and 6 seconds")

    @app.exception_handler(RequestValidationError)
    async def invalid_request(_request, _error):
        return JSONResponse(status_code=422, content={"detail": "Invalid personalisation request"})

    @app.get("/health")
    async def health():
        return {"status": "ok", "provider": selected.source}

    @app.post("/v1/personalise", response_model=PersonaliseResponse)
    async def endpoint(request: PersonaliseRequest):
        return await personalise(request, selected, deadline)

    return app


app = create_app()

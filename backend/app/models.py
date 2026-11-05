from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator

Tag = Literal["PHOTOGRAPHY", "CREATIVITY", "OUTDOORS", "GAMES", "FOOD",
              "MUSIC", "CONVERSATION", "MOVEMENT"]
Category = Literal["WALKING", "ART", "GAMES", "FOOD", "MUSIC", "EXERCISE", "CONVERSATION"]
Framing = Literal["SHARED_MOMENT", "SMALL_DISCOVERY", "TIME_TOGETHER"]
Reason = Literal["timeout", "rate_limit", "provider_unavailable", "invalid_output"]


class StrictModel(BaseModel):
    model_config = ConfigDict(extra="forbid", strict=True)


class Participant(StrictModel):
    interests: list[Tag] = Field(max_length=8)


class CandidateFacts(StrictModel):
    id: str = Field(pattern=r"^[a-z0-9-]{1,80}$")
    minutes: int = Field(gt=0, le=2147483647)
    costCents: int = Field(ge=0, le=9223372036854775807)
    currency: Literal["EUR"]
    setting: Literal["INDOORS", "OUTDOORS", "EITHER"]
    intensity: Literal["GENTLE", "LIGHT", "MODERATE"]
    interests: list[Tag] = Field(max_length=8)
    categories: list[Category] = Field(min_length=1, max_length=7)


class PersonaliseRequest(StrictModel):
    version: Literal[1]
    participants: list[Participant] = Field(min_length=2, max_length=2)
    candidates: list[CandidateFacts] = Field(min_length=1, max_length=3)

    @model_validator(mode="after")
    def distinct_ids(self):
        ids = [c.id for c in self.candidates]
        if len(ids) != len(set(ids)):
            raise ValueError("Candidate IDs must be distinct")
        return self


class Choice(StrictModel):
    id: str = Field(max_length=80)
    framing: Framing
    focus: list[Tag | None] = Field(min_length=2, max_length=2)


class ProviderOutput(StrictModel):
    choices: list[Choice] = Field(min_length=1, max_length=3)


class PersonaliseResponse(StrictModel):
    version: Literal[1] = 1
    source: Literal["DEMO", "LIVE_AI", "CURATED_FALLBACK"]
    model: str | None = None
    reason: Reason | None = None
    choices: list[Choice]


def validate_output(raw: str, request: PersonaliseRequest) -> list[Choice]:
    # No model-authored prose/facts/steps are accepted, even with correct numbers.
    output = ProviderOutput.model_validate_json(raw)
    if [c.id for c in output.choices] != [c.id for c in request.candidates]:
        raise ValueError("Missing, duplicated, reordered or unknown candidate")
    for choice, candidate in zip(output.choices, request.candidates):
        for focus, person in zip(choice.focus, request.participants):
            allowed = set(candidate.interests) & set(person.interests)
            if (allowed and focus not in allowed) or (not allowed and focus is not None):
                raise ValueError("Unsupported interest claim")
    return output.choices

from typing import Optional

from pydantic import BaseModel, Field, PositiveInt


class UserCreate(BaseModel):
    name: str = Field(..., min_length=1, max_length=64, description="Display name")


class User(BaseModel):
    id: int
    name: str
    created_at: str


class SessionCreate(BaseModel):
    user_id: int = Field(..., gt=0, description="Existing user identifier")
    minutes: PositiveInt = Field(..., description="Minutes spent watching Reels")
    note: Optional[str] = Field(None, max_length=200, description="Optional context")


class Session(BaseModel):
    id: int
    user_id: int
    minutes: int
    note: Optional[str]
    recorded_at: str


class LeaderboardEntry(BaseModel):
    user_id: int
    name: str
    total_minutes: int
    sessions: int


class UserStat(BaseModel):
    user_id: int
    name: str
    total_minutes: float
    sessions: int
    avg_minutes: float

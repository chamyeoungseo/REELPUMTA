from fastapi import FastAPI, HTTPException, Query, status

from app import database
from app.models import (
    LeaderboardEntry,
    Session,
    SessionCreate,
    User,
    UserCreate,
    UserStat,
)

app = FastAPI(
    title="REELPUMTA",
    description="Track and compare time spent watching Instagram Reels.",
    version="0.1.0",
)


@app.on_event("startup")
def _startup() -> None:
    database.init_db()


def ensure_user(user_id: int) -> None:
    if not database.user_exists(user_id):
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"User with id {user_id} does not exist.",
        )


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}


@app.post("/users", response_model=User, status_code=status.HTTP_201_CREATED)
def create_user(payload: UserCreate) -> User:
    try:
        user = database.create_user(payload.name.strip())
        return User(**user)
    except Exception as exc:  # sqlite raises generic exceptions for constraint issues
        if "UNIQUE constraint" in str(exc):
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="User name already exists.",
            ) from exc
        raise


@app.get("/users", response_model=list[User])
def get_users() -> list[User]:
    return [User(**u) for u in database.list_users()]


@app.post("/sessions", response_model=Session, status_code=status.HTTP_201_CREATED)
def create_session(payload: SessionCreate) -> Session:
    ensure_user(payload.user_id)
    session = database.log_session(payload.user_id, payload.minutes, payload.note)
    return Session(**session)


@app.get("/leaderboard", response_model=list[LeaderboardEntry])
def get_leaderboard(limit: int = Query(20, ge=1, le=100)) -> list[LeaderboardEntry]:
    entries = database.leaderboard(limit)
    return [LeaderboardEntry(**entry) for entry in entries]


@app.get("/stats", response_model=list[UserStat])
def get_stats() -> list[UserStat]:
    stats = database.user_statistics()
    return [UserStat(**stat) for stat in stats]


@app.get("/sessions/recent", response_model=list[Session])
def get_recent_sessions(limit: int = Query(10, ge=1, le=100)) -> list[Session]:
    sessions = database.recent_sessions(limit)
    return [Session(**session) for session in sessions]

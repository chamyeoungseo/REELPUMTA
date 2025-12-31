import importlib
import os
from pathlib import Path

import pytest
from fastapi.testclient import TestClient


@pytest.fixture()
def client(tmp_path: Path) -> TestClient:
    os.environ["REELPUMTA_DB_PATH"] = str(tmp_path / "test.db")
    import app.main as main

    importlib.reload(main.database)
    importlib.reload(main)
    main.database.init_db()
    return TestClient(main.app)


def test_user_creation_and_duplicate(client: TestClient) -> None:
    response = client.post("/users", json={"name": "alice"})
    assert response.status_code == 201
    user = response.json()
    assert user["name"] == "alice"

    dup = client.post("/users", json={"name": "alice"})
    assert dup.status_code == 400
    assert dup.json()["detail"] == "User name already exists."


def test_sessions_and_leaderboard(client: TestClient) -> None:
    alice = client.post("/users", json={"name": "alice"}).json()
    bob = client.post("/users", json={"name": "bob"}).json()

    client.post("/sessions", json={"user_id": alice["id"], "minutes": 15})
    client.post("/sessions", json={"user_id": alice["id"], "minutes": 10})
    client.post("/sessions", json={"user_id": bob["id"], "minutes": 5})

    leaderboard = client.get("/leaderboard").json()
    assert leaderboard[0]["name"] == "alice"
    assert leaderboard[0]["total_minutes"] == 25
    assert leaderboard[0]["sessions"] == 2

    stats = client.get("/stats").json()
    alice_stats = next(stat for stat in stats if stat["name"] == "alice")
    assert alice_stats["total_minutes"] == 25
    assert alice_stats["avg_minutes"] == 12.5

import os
import sqlite3
from contextlib import contextmanager
from pathlib import Path
from typing import Iterable, List, Optional


def get_db_path() -> Path:
    env_path = os.getenv("REELPUMTA_DB_PATH")
    if env_path:
        return Path(env_path)
    return Path(__file__).resolve().parent.parent / "reelpumta.db"


@contextmanager
def get_connection():
    db_path = get_db_path()
    db_path.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(db_path)
    conn.row_factory = sqlite3.Row
    try:
        yield conn
        conn.commit()
    finally:
        conn.close()


def init_db() -> None:
    with get_connection() as conn:
        conn.execute(
            """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
            """
        )
        conn.execute(
            """
            CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                minutes INTEGER NOT NULL CHECK (minutes > 0),
                note TEXT,
                recorded_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """
        )


def create_user(name: str) -> dict:
    with get_connection() as conn:
        cursor = conn.execute(
            "INSERT INTO users (name) VALUES (?)",
            (name,),
        )
        user_id = cursor.lastrowid
        row = conn.execute(
            "SELECT id, name, created_at FROM users WHERE id = ?", (user_id,)
        ).fetchone()
        return dict(row)


def list_users() -> List[dict]:
    with get_connection() as conn:
        rows = conn.execute(
            "SELECT id, name, created_at FROM users ORDER BY created_at DESC"
        ).fetchall()
        return [dict(row) for row in rows]


def user_exists(user_id: int) -> bool:
    with get_connection() as conn:
        row = conn.execute("SELECT 1 FROM users WHERE id = ?", (user_id,)).fetchone()
        return row is not None


def log_session(user_id: int, minutes: int, note: Optional[str]) -> dict:
    with get_connection() as conn:
        cursor = conn.execute(
            "INSERT INTO sessions (user_id, minutes, note) VALUES (?, ?, ?)",
            (user_id, minutes, note),
        )
        session_id = cursor.lastrowid
        row = conn.execute(
            """
            SELECT id, user_id, minutes, note, recorded_at
            FROM sessions
            WHERE id = ?
            """,
            (session_id,),
        ).fetchone()
        return dict(row)


def leaderboard(limit: int = 20) -> List[dict]:
    with get_connection() as conn:
        rows = conn.execute(
            """
            SELECT
                u.id AS user_id,
                u.name,
                COALESCE(SUM(s.minutes), 0) AS total_minutes,
                COUNT(s.id) AS sessions
            FROM users u
            LEFT JOIN sessions s ON u.id = s.user_id
            GROUP BY u.id
            ORDER BY total_minutes DESC, u.name ASC
            LIMIT ?
            """,
            (limit,),
        ).fetchall()
        return [dict(row) for row in rows]


def user_statistics() -> List[dict]:
    with get_connection() as conn:
        rows = conn.execute(
            """
            SELECT
                u.id AS user_id,
                u.name,
                COALESCE(SUM(s.minutes), 0) AS total_minutes,
                COUNT(s.id) AS sessions,
                COALESCE(ROUND(AVG(s.minutes), 2), 0) AS avg_minutes
            FROM users u
            LEFT JOIN sessions s ON u.id = s.user_id
            GROUP BY u.id
            ORDER BY u.name ASC
            """
        ).fetchall()
        return [dict(row) for row in rows]


def recent_sessions(limit: int = 10) -> List[dict]:
    with get_connection() as conn:
        rows = conn.execute(
            """
            SELECT s.id, s.user_id, u.name, s.minutes, s.note, s.recorded_at
            FROM sessions s
            JOIN users u ON s.user_id = u.id
            ORDER BY s.recorded_at DESC
            LIMIT ?
            """,
            (limit,),
        ).fetchall()
        return [dict(row) for row in rows]

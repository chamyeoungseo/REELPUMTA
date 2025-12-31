package com.reelpumta.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    suspend fun getUsers(): List<UserEntity>
}

@Dao
interface SessionDao {
    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Query(
        """
        SELECT users.name AS userName, sessions.id, sessions.userId, sessions.minutes, sessions.note, sessions.recordedAt
        FROM sessions
        JOIN users ON sessions.userId = users.id
        ORDER BY sessions.recordedAt DESC
        LIMIT :limit
    """,
    )
    suspend fun recentSessions(limit: Int): List<SessionWithUser>

    @Query(
        """
        SELECT users.id AS userId, users.name AS userName, SUM(sessions.minutes) AS totalMinutes, COUNT(sessions.id) AS sessionCount
        FROM users
        LEFT JOIN sessions ON users.id = sessions.userId
        GROUP BY users.id, users.name
        ORDER BY totalMinutes DESC
    """,
    )
    suspend fun leaderboard(): List<LeaderboardEntry>
}

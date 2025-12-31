package com.reelpumta.data

class ReelpumtaRepository(
    private val userDao: UserDao,
    private val sessionDao: SessionDao,
) {

    suspend fun addUser(name: String): Boolean {
        if (name.isBlank()) return false
        val id = userDao.insert(UserEntity(name = name.trim()))
        return id != -1L
    }

    suspend fun addSession(userId: Long, minutes: Int, note: String?): Boolean {
        if (minutes <= 0) return false
        sessionDao.insertSession(
            SessionEntity(
                userId = userId,
                minutes = minutes,
                note = note?.takeIf { it.isNotBlank() },
            ),
        )
        return true
    }

    suspend fun loadUsers(): List<User> = userDao.getUsers().map { User(it.id, it.name) }

    suspend fun loadLeaderboard(): List<LeaderboardEntry> = sessionDao.leaderboard()

    suspend fun loadRecentSessions(limit: Int = 10): List<SessionWithUser> = sessionDao.recentSessions(limit)
}

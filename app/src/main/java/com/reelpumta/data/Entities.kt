package com.reelpumta.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val minutes: Int,
    val note: String?,
    val recordedAt: Long = System.currentTimeMillis(),
)

data class User(
    val id: Long,
    val name: String,
)

data class LocalSession(
    val id: Long,
    val userId: Long,
    val minutes: Int,
    val note: String?,
    val recordedAt: Long,
)

data class SessionWithUser(
    val id: Long,
    val userId: Long,
    val userName: String,
    val minutes: Int,
    val note: String?,
    val recordedAt: Long,
)

data class LeaderboardEntry(
    val userId: Long,
    val userName: String,
    val totalMinutes: Int,
    val sessionCount: Int,
)

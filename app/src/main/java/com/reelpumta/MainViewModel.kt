package com.reelpumta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.reelpumta.data.LeaderboardEntry
import com.reelpumta.data.ReelpumtaRepository
import com.reelpumta.data.SessionWithUser
import com.reelpumta.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UiState(
    val users: List<User> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val recentSessions: List<SessionWithUser> = emptyList(),
)

class MainViewModel(
    private val repository: ReelpumtaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                users = repository.loadUsers(),
                leaderboard = repository.loadLeaderboard(),
                recentSessions = repository.loadRecentSessions(),
            )
        }
    }

    suspend fun addUser(name: String) {
        val added = repository.addUser(name)
        if (added) refresh()
    }

    suspend fun addSession(userId: Long, minutes: Int, note: String?) {
        val added = repository.addSession(userId, minutes, note)
        if (added) refresh()
    }

    companion object {
        fun factory(repository: ReelpumtaRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(repository) as T
                }
            }
        }
    }
}

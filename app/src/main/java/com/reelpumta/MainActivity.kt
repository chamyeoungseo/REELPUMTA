package com.reelpumta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.reelpumta.data.AppDatabase
import com.reelpumta.data.LocalSession
import com.reelpumta.data.LeaderboardEntry
import com.reelpumta.data.ReelpumtaRepository
import com.reelpumta.data.SessionWithUser
import com.reelpumta.data.User
import com.reelpumta.ui.theme.REELPUMTATheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        MainViewModel.factory(ReelpumtaRepository(db.userDao(), db.sessionDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            REELPUMTATheme {
                val state by viewModel.state.collectAsState()
                MainScaffold(
                    state = state,
                    onAddUser = { name -> lifecycleScope.launch { viewModel.addUser(name) } },
                    onAddSession = { userId, minutes, note ->
                        lifecycleScope.launch { viewModel.addSession(userId, minutes, note) }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    state: UiState,
    onAddUser: (String) -> Unit,
    onAddSession: (Long, Int, String?) -> Unit,
) {
    var showUserDialog by remember { mutableStateOf(false) }
    var showSessionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text(text = "REELPUMTA") },
                actions = {
                    IconButton(onClick = { showUserDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add user")
                    }
                    IconButton(onClick = { showSessionDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add session")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionTitle(text = "리더보드")
                if (state.leaderboard.isEmpty()) {
                    Text("사용자를 추가하고 세션을 기록해보세요.")
                } else {
                    state.leaderboard.forEachIndexed { index, entry ->
                        LeaderboardRow(rank = index + 1, entry = entry)
                    }
                }
            }
            item {
                SectionTitle(text = "최근 기록")
                if (state.recentSessions.isEmpty()) {
                    Text("아직 기록이 없습니다.")
                } else {
                    state.recentSessions.forEach {
                        SessionRow(session = it)
                    }
                }
            }
        }
    }

    if (showUserDialog) {
        NameDialog(
            title = "사용자 추가",
            onDismiss = { showUserDialog = false },
            onConfirm = { name ->
                onAddUser(name)
                showUserDialog = false
            },
        )
    }

    if (showSessionDialog) {
        SessionDialog(
            users = state.users,
            onDismiss = { showSessionDialog = false },
            onConfirm = { userId, minutes, note ->
                onAddSession(userId, minutes, note)
                showSessionDialog = false
            },
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun LeaderboardRow(rank: Int, entry: LeaderboardEntry) {
    Text(
        text = "$rank. ${entry.userName} - ${entry.totalMinutes}분 (횟수 ${entry.sessionCount}회)",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun SessionRow(session: SessionWithUser) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("${session.userName} - ${session.minutes}분", style = MaterialTheme.typography.bodyLarge)
        session.note?.takeIf { it.isNotBlank() }?.let {
            Text("메모: $it", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun NameDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("이름") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim()) },
                enabled = name.isNotBlank(),
            ) {
                Text("추가")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        },
    )
}

@Composable
fun SessionDialog(
    users: List<User>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int, String?) -> Unit,
) {
    var minutes by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf(users.firstOrNull()?.id ?: -1L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "시청 기록 추가") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (users.isEmpty()) {
                    Text("먼저 사용자를 추가해주세요.", color = MaterialTheme.colorScheme.error)
                } else {
                    UserDropdown(
                        users = users,
                        selectedUser = selectedUser,
                        onSelected = { selectedUser = it },
                    )
                }
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it.filter { ch -> ch.isDigit() } },
                    label = { Text("시청 시간(분)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("메모 (선택)") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = users.isNotEmpty() && minutes.isNotBlank(),
                onClick = {
                    val duration = minutes.toIntOrNull() ?: 0
                    if (duration > 0 && selectedUser != -1L) {
                        onConfirm(selectedUser, duration, note.ifBlank { null })
                    }
                },
            ) {
                Text("저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        },
    )
}

@Composable
fun UserDropdown(
    users: List<User>,
    selectedUser: Long,
    onSelected: (Long) -> Unit,
) {
    Column {
        Text("사용자")
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(users) { user ->
                val isSelected = user.id == selectedUser
                val text = if (isSelected) "• ${user.name}" else user.name
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .clickable { onSelected(user.id) },
                )
                if (users.lastOrNull() != user) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
        if (users.isNotEmpty()) {
            Text(
                text = "선택: ${users.firstOrNull { it.id == selectedUser }?.name ?: users.first().name}",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
            )
        }
    }
}

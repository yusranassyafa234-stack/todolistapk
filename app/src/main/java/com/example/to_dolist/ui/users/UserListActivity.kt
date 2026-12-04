package com.example.to_dolist.ui.users

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.to_dolist.R
import com.example.to_dolist.model.User
import com.example.to_dolist.network.RetrofitClient
import com.example.to_dolist.theme.ToDoListTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity untuk menampilkan daftar 10 pengguna dari JSONPlaceholder
 * menggunakan Kotlin Coroutine (lifecycleScope.launch + withContext(Dispatchers.IO)).
 */
class UserListActivity : ComponentActivity() {

    private var usersState by mutableStateOf<List<User>>(emptyList())
    private var isLoadingState by mutableStateOf(false)
    private var isErrorState by mutableStateOf(false)
    private var statusMessageState by mutableStateOf("")
    private var loadJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        statusMessageState = getString(R.string.memuat_data)

        setContent {
            ToDoListTheme {
                UserListScreen(
                    users = usersState,
                    isLoading = isLoadingState,
                    isError = isErrorState,
                    statusMessage = statusMessageState,
                    onRefresh = { loadUsers(simulateDelay = false) },
                    onSimulateSlowLoad = { loadUsers(simulateDelay = true) },
                    onBack = { finish() }
                )
            }
        }

        // Muat data otomatis saat Activity pertama kali dibuka
        loadUsers(simulateDelay = false)
    }

    /**
     * Memuat daftar pengguna secara asinkron dengan lifecycleScope.launch.
     * Otomatis dibatalkan saat Activity ditutup atau layar diputar.
     */
    private fun loadUsers(simulateDelay: Boolean) {
        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            try {
                isLoadingState = true
                isErrorState = false

                if (simulateDelay) {
                    statusMessageState = "Simulasi proses lama (3 detik)..."
                    delay(3000)
                }

                statusMessageState = getString(R.string.memuat_data)

                val fetchedUsers = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getUsers()
                }

                usersState = fetchedUsers
                statusMessageState = getString(R.string.pengguna_dimuat)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                usersState = emptyList()
                isErrorState = true
                statusMessageState = getString(R.string.gagal_terhubung)
                Toast.makeText(
                    this@UserListActivity,
                    getString(R.string.gagal_terhubung),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                isLoadingState = false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    users: List<User>,
    isLoading: Boolean,
    isError: Boolean,
    statusMessage: String,
    onRefresh: () -> Unit,
    onSimulateSlowLoad: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Daftar Pengguna",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "JSONPlaceholder API • Coroutine",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text(
                            text = "←",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Kartu Status Loading / Sukses / Error
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isError -> MaterialTheme.colorScheme.errorContainer
                        isLoading -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                    Text(
                        text = statusMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            isError -> MaterialTheme.colorScheme.onErrorContainer
                            isLoading -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tombol Aksi: Muat Ulang & Simulasi Proses Lama (delay 3000ms)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Muat Ulang", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onSimulateSlowLoad,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Simulasi Lama (3s)", fontSize = 13.sp)
                }
            }

            // Daftar 10 Pengguna
            if (users.isEmpty() && !isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isError) "Tidak ada data karena koneksi gagal." else "Belum ada data pengguna.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(users, key = { it.id }) { user ->
                        UserCard(user = user)
                    }
                }
            }
        }
    }
}

@Composable
fun UserCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "@${user.username}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = user.email,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )

            if (user.phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📞 ${user.phone}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

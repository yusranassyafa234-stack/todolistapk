package com.example.to_dolist.ui.device

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.to_dolist.theme.ToDoListTheme
import com.example.to_dolist.util.NotificationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar khusus eksplorasi fitur perangkat (Pertemuan 12):
 * - Latihan 3: Notifikasi lokal + izin Android 13+
 * - Latihan 4: Kamera lewat aplikasi bawaan (TakePicturePreview)
 * - Latihan 5: Lokasi terakhir perangkat (LocationManager)
 */
class DeviceActivity : ComponentActivity() {

    private var photoBitmapState by mutableStateOf<Bitmap?>(null)
    private var statusTextState by mutableStateOf(
        "Siap menguji fitur perangkat. Pilih tombol Notifikasi, Kamera, atau Lokasi."
    )

    // Launcher izin notifikasi (Android 13+)
    private val requestNotifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            kirimNotifikasiLatihan()
        } else {
            statusTextState = "Izin notifikasi ditolak. Aktifkan manual di Pengaturan > Aplikasi > To-Do List > Izin > Notifikasi."
        }
    }

    // Launcher kamera bawaan (tidak memerlukan izin CAMERA)
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            photoBitmapState = bitmap
            statusTextState = "Foto berhasil diambil (${bitmap.width}x${bitmap.height} px) dari kamera bawaan."
        } else {
            statusTextState = "Pengambilan foto dibatalkan oleh pengguna."
        }
    }

    // Launcher izin lokasi (FINE + COARSE)
    private val requestLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            bacaLokasiTerakhir()
        } else {
            statusTextState = "Izin lokasi ditolak. Aktifkan di Pengaturan > Aplikasi > To-Do List > Izin > Lokasi."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Latihan 3: Buat NotificationChannel sekali saat layar dibuka
        NotificationHelper.ensureChannel(this)

        setContent {
            ToDoListTheme {
                DeviceScreen(
                    photoBitmap = photoBitmapState,
                    statusText = statusTextState,
                    onTestNotification = { cekDanKirimNotifikasi() },
                    onOpenCamera = { bukaKameraBawaan() },
                    onCheckLocation = { cekDanBacaLokasi() },
                    onBack = { finish() }
                )
            }
        }
    }

    private fun cekDanKirimNotifikasi() {
        if (NotificationHelper.hasNotificationPermission(this)) {
            kirimNotifikasiLatihan()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun kirimNotifikasiLatihan() {
        val sent = NotificationHelper.showNotification(
            context = this,
            title = "To-Do List • Info Perangkat",
            message = "Notifikasi lokal berhasil tampil! Ketuk untuk kembali ke daftar tugas.",
            notifId = 1201
        )
        statusTextState = if (sent) {
            "Notifikasi berhasil dikirim. Geser panel atas HP untuk melihat dan mengetuknya."
        } else {
            "Gagal mengirim notifikasi karena izin belum diberikan."
        }
    }

    private fun bukaKameraBawaan() {
        try {
            takePictureLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            statusTextState = "Aplikasi kamera tidak ditemukan di perangkat ini."
        }
    }

    private fun cekDanBacaLokasi() {
        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            bacaLokasiTerakhir()
        } else {
            requestLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @Suppress("MissingPermission")
    private fun bacaLokasiTerakhir() {
        val manager = getSystemService(LOCATION_SERVICE) as LocationManager
        val gpsEnabled = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val networkEnabled = manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!gpsEnabled && !networkEnabled) {
            statusTextState = "GPS / Lokasi perangkat mati. Silakan nyalakan Lokasi di Pengaturan atau panel cepat, lalu coba lagi."
            return
        }

        val lokasi: Location? = try {
            manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: SecurityException) {
            null
        }

        if (lokasi == null) {
            statusTextState = "Lokasi terakhir belum tersedia (null). Buka aplikasi Peta sebentar agar GPS mengunci posisi, lalu kembali ke sini."
            return
        }

        val waktu = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.forLanguageTag("id-ID")).format(Date(lokasi.time))
        statusTextState = buildString {
            append("Lokasi Terakhir Perangkat:\n")
            append("• Lintang : ${String.format(Locale.US, "%.6f", lokasi.latitude)}\n")
            append("• Bujur   : ${String.format(Locale.US, "%.6f", lokasi.longitude)}\n")
            append("• Akurasi : ±${lokasi.accuracy.toInt()} meter\n")
            append("• Waktu   : $waktu")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceScreen(
    photoBitmap: Bitmap?,
    statusText: String,
    onTestNotification: () -> Unit,
    onOpenCamera: () -> Unit,
    onCheckLocation: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Fitur Perangkat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Notifikasi, Kamera & Lokasi (P12)",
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Area Preview Foto Hasil Kamera
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap.asImageBitmap(),
                            contentDescription = "Foto hasil kamera",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("📷", fontSize = 36.sp)
                            Text(
                                text = "Pratinjau Foto Kamera",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tekan tombol Kamera untuk mengambil foto",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }

            // Tiga Tombol Fitur Perangkat
            Button(
                onClick = onTestNotification,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🔔 Uji Notifikasi Lokal", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onOpenCamera,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("📷 Ambil Foto (Kamera Bawaan)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onCheckLocation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("📍 Baca Lokasi Terakhir", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            // Kartu Status Hasil & Penolakan Izin
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Status Perangkat",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Kembali ke Beranda", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

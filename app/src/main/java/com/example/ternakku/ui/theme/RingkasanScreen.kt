package com.example.ternakku.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.HewanItem
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RingkasanScreen(
    hewanList: List<HewanItem>,
    username: String,
    onRefresh: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (HewanItem) -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    val totalCount = hewanList.size
    val tersediaCount = hewanList.count { it.status.equals("tersedia", ignoreCase = true) }
    val terjualCount = hewanList.count { it.status.equals("terjual", ignoreCase = true) }
    
    val nilaiAset = hewanList
        .filter { it.status.equals("tersedia", ignoreCase = true) }
        .sumOf { it.harga ?: 0 }

    val formattedAset = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(nilaiAset)
        .replace("IDR", "Rp")
        .substringBefore(",")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("R", color = PrimaryIndigo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("TernakKU", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                            Text("Halo, $username", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.DarkGray)
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.DarkGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBg)
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
                NavigationBar(containerColor = LightBg) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { onNavigateTab(0) },
                        icon = { Icon(Icons.Default.Refresh, contentDescription = "Ringkasan") },
                        label = { Text("Ringkasan") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = Color(0xFFEEF2FF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { onNavigateTab(1) },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Katalog") },
                        label = { Text("Katalog") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = PrimaryIndigo,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        },
        containerColor = LightBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Asset Card with Blue-Purple Gradient
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BluePurpleGradient)
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("NILAI ASET TERSEDIA", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(formattedAset, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "$tersediaCount tersedia dari $totalCount ekor",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val progress = if (totalCount > 0) tersediaCount.toFloat() / totalCount else 0f
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.3f),
                            )
                        }
                    }
                }
            }

            item {
                // 3 Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard("Total", totalCount.toString(), Color(0xFF374151), Modifier.weight(1f))
                    StatCard("Tersedia", tersediaCount.toString(), PrimaryIndigo, Modifier.weight(1f))
                    StatCard("Terjual", terjualCount.toString(), AccentOrange, Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TERBARU DI KATALOG", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                    TextButton(onClick = { onNavigateTab(1) }) {
                        Text("Lihat Semua", color = PrimaryIndigo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (hewanList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEEF2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🐾", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Katalog Masih Kosong", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tambahkan data ternak pertama untuk mulai", fontSize = 13.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onAddClick,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Tambah Ternak", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(hewanList.take(3), key = { it.id }) { hewan ->
                    HewanCardItem(hewan = hewan, onClick = { onItemClick(hewan) })
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun", fontWeight = FontWeight.Bold) },
            text = { Text("Sesi login akan dihapus dari perangkat ini. Lanjutkan keluar?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("Keluar", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = PrimaryIndigo)
                }
            }
        )
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun HewanCardItem(hewan: HewanItem, onClick: () -> Unit) {
    val isTerjual = hewan.status.equals("terjual", ignoreCase = true)
    val priceFormatted = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(hewan.harga ?: 0)
        .replace("IDR", "Rp")
        .substringBefore(",")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEEF2FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hewan.nama?.take(1)?.uppercase() ?: "T",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryIndigo,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = hewan.nama ?: "Tanpa Nama",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = hewan.jenis ?: "-",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        if (!hewan.tanggal_lahir.isNullOrBlank()) {
                            Text(" • ", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = hewan.tanggal_lahir,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = priceFormatted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PrimaryIndigo
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isTerjual) Color(0xFFFEF3C7) else Color(0xFFEEF2FF)
            ) {
                Text(
                    text = if (isTerjual) "Terjual" else "Tersedia",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isTerjual) AccentOrange else PrimaryIndigo
                )
            }
        }
    }
}

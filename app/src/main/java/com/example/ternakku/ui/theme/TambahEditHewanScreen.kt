package com.example.ternakku.ui.theme

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.HewanItem
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahEditHewanScreen(
    hewanToEdit: HewanItem? = null,
    onBack: () -> Unit,
    onSave: (nama: String, jenis: String, tanggalLahir: String?, harga: Int?, status: String) -> Unit
) {
    val context = LocalContext.current
    val isEdit = hewanToEdit != null

    var nama by remember { mutableStateOf(hewanToEdit?.nama ?: "") }
    var jenis by remember { mutableStateOf(hewanToEdit?.jenis ?: "") }
    var tanggalLahir by remember { mutableStateOf(hewanToEdit?.tanggal_lahir ?: "") }
    var hargaText by remember { mutableStateOf(hewanToEdit?.harga?.toString() ?: "") }
    var status by remember { mutableStateOf(hewanToEdit?.status ?: "tersedia") }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            val formattedMonth = String.format(Locale.US, "%02d", selectedMonth + 1)
            val formattedDay = String.format(Locale.US, "%02d", selectedDay)
            tanggalLahir = "$selectedYear-$formattedMonth-$formattedDay"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        // Restrict future dates: max date is today
        datePicker.maxDate = System.currentTimeMillis()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Data Ternak" else "Tambah Ternak", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBg)
            )
        },
        containerColor = LightBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Identitas Ternak Section
            Text("IDENTITAS TERNAK", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { input ->
                            // Allow only letters, numbers, and spaces (no symbols)
                            nama = input.filter { ch -> ch.isLetterOrDigit() || ch.isWhitespace() }
                        },
                        label = { Text("Nama Ternak * (Tanpa Simbol)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryIndigo,
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { input ->
                            // Allow only letters, numbers, and spaces (no symbols)
                            jenis = input.filter { ch -> ch.isLetterOrDigit() || ch.isWhitespace() }
                        },
                        label = { Text("Jenis Ternak * (Tanpa Simbol)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryIndigo,
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = { Text("Tanggal Lahir (Opsional - Masa Lalu / Hari Ini)") },
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal", tint = PrimaryIndigo)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() },
                        readOnly = false,
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryIndigo,
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )
                }
            }

            // Harga & Status Section
            Text("HARGA & STATUS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = hargaText,
                        onValueChange = { hargaText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga Jual (Rp) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryIndigo,
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        )
                    )

                    Column {
                        Text("Status Ketersediaan", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("tersedia" to "Tersedia", "terjual" to "Terjual").forEach { (key, label) ->
                                val isSelected = status.equals(key, ignoreCase = true)
                                Button(
                                    onClick = { status = key },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) PrimaryIndigo else Color(0xFFF3F4F6),
                                        contentColor = if (isSelected) Color.White else Color.DarkGray
                                    )
                                ) {
                                    Text(label, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val hargaInt = hargaText.toIntOrNull() ?: 0
                    onSave(nama.trim(), jenis.trim(), tanggalLahir.trim().ifBlank { null }, hargaInt, status)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = nama.isNotBlank() && jenis.isNotBlank() && hargaText.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Ternak", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

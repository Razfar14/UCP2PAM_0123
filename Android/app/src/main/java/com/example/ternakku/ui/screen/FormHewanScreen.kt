package com.example.ternakku.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.ui.components.animalGradientColors
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.theme.BgCream
import com.example.ternakku.ui.theme.BorderLight
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerSoftBg
import com.example.ternakku.ui.theme.GreenIconBg
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.SurfaceWhite
import com.example.ternakku.ui.theme.TextPrimary
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.UrbanistFontFamily
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var hargaText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var initializedForEdit by remember(hewanId) { mutableStateOf(false) }

    var jenisDropdownExpanded by remember { mutableStateOf(false) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val jenisOptions = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam")
    val statusOptions = listOf("tersedia" to "Tersedia", "terjual" to "Terjual")

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            viewModel.loadHewanDetail(hewanId)
        } else {
            viewModel.clearSelectedHewan()
        }
    }

    // Isi field saat data edit berhasil dimuat
    LaunchedEffect(uiState.selectedHewan, isEditMode) {
        val selected = uiState.selectedHewan
        if (isEditMode && selected != null && selected.id == hewanId && !initializedForEdit) {
            nama = selected.nama
            jenis = selected.jenis
            tanggalLahir = selected.tanggalLahir?.take(10) ?: ""
            status = selected.status.ifBlank { "tersedia" }
            hargaText = selected.harga.toString()
            initializedForEdit = true
        }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        if (uiState.actionSuccessMessage != null) {
            viewModel.clearMessages()
            onNavigateBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ==================== TOP BAR ====================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite)
                        .clickable(onClick = onNavigateBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Kembali",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = if (isEditMode) "Edit Ternak" else "Tambah Ternak",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimary
                )
            }

            // ==================== PREVIEW / UPLOAD BANNER ====================
            val previewColors = if (jenis.isNotBlank()) {
                animalGradientColors(jenis, hewanId ?: 1)
            } else {
                null
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (previewColors != null) {
                            Modifier.background(Brush.verticalGradient(previewColors))
                        } else {
                            Modifier
                                .background(GreenIconBg)
                                .drawBehind {
                                    drawRoundRect(
                                        color = GreenPrimary.copy(alpha = 0.45f),
                                        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                        )
                                    )
                                }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (previewColors != null) R.drawable.ic_leaf else R.drawable.ic_plus
                        ),
                        contentDescription = null,
                        tint = if (previewColors != null) Color.White else GreenPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (nama.isNotBlank()) {
                            "$nama (${jenis.ifBlank { "Ternak" }})"
                        } else {
                            "Kartu katalog otomatis menyesuaikan jenis hewan"
                        },
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = if (previewColors != null) Color.White else GreenPrimary
                    )
                }
            }

            // ==================== ERROR MESSAGE ====================
            val displayError = localError ?: uiState.errorMessage
            if (!displayError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DangerSoftBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = displayError,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = DangerRed
                    )
                }
            }

            // ==================== NAMA HEWAN ====================
            FormTextField(
                label = "Nama Hewan",
                value = nama,
                onValueChange = {
                    nama = it
                    localError = null
                },
                placeholder = "Contoh: Sapi Limousin"
            )

            // ==================== JENIS (DROPDOWN) ====================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Jenis",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceWhite)
                            .border(1.2.dp, BorderLight, RoundedCornerShape(16.dp))
                            .clickable { jenisDropdownExpanded = true }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = jenis.ifBlank { "Pilih jenis" },
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = if (jenis.isBlank()) TextSecondary else TextPrimary
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_down),
                            contentDescription = "Pilih Jenis",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = jenisDropdownExpanded,
                        onDismissRequest = { jenisDropdownExpanded = false },
                        containerColor = SurfaceWhite
                    ) {
                        jenisOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                },
                                onClick = {
                                    jenis = option
                                    jenisDropdownExpanded = false
                                    localError = null
                                }
                            )
                        }
                    }
                }
            }

            // ==================== ROW 2 KOLOM: TANGGAL LAHIR & STATUS ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tanggal Lahir (DatePicker)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tanggal Lahir",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceWhite)
                            .border(1.2.dp, BorderLight, RoundedCornerShape(16.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = tanggalLahir.ifBlank { "YYYY-MM-DD" },
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (tanggalLahir.isBlank()) TextSecondary else TextPrimary
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_cal),
                            contentDescription = "Pilih Tanggal",
                            tint = GreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Status Dropdown (tersedia / terjual)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Status",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceWhite)
                                .border(1.2.dp, BorderLight, RoundedCornerShape(16.dp))
                                .clickable { statusDropdownExpanded = true }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (status.equals("tersedia", ignoreCase = true)) "Tersedia" else "Terjual",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_down),
                                contentDescription = "Pilih Status",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = statusDropdownExpanded,
                            onDismissRequest = { statusDropdownExpanded = false },
                            containerColor = SurfaceWhite
                        ) {
                            statusOptions.forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    },
                                    onClick = {
                                        status = value
                                        statusDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ==================== HARGA ====================
            FormTextField(
                label = "Harga (Rp)",
                value = hargaText,
                onValueChange = { input ->
                    hargaText = input.filter { it.isDigit() }
                    localError = null
                },
                placeholder = "Contoh: 28500000",
                keyboardType = KeyboardType.Number,
                helperText = hargaText.toIntOrNull()?.takeIf { it > 0 }?.let { "Format: ${formatRupiah(it)}" }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ==================== TOMBOL SIMPAN ====================
            Button(
                onClick = {
                    val parsedHarga = hargaText.toIntOrNull()
                    when {
                        nama.isBlank() -> localError = "Nama hewan wajib diisi"
                        jenis.isBlank() -> localError = "Jenis hewan wajib dipilih"
                        parsedHarga == null || parsedHarga <= 0 -> localError = "Harga harus berupa angka lebih dari 0"
                        else -> {
                            localError = null
                            if (hewanId != null) {
                                viewModel.updateHewan(
                                    id = hewanId,
                                    nama = nama,
                                    jenis = jenis,
                                    tanggalLahir = tanggalLahir.ifBlank { null },
                                    harga = parsedHarga,
                                    status = status
                                )
                            } else {
                                viewModel.createHewan(
                                    nama = nama,
                                    jenis = jenis,
                                    tanggalLahir = tanggalLahir.ifBlank { null },
                                    harga = parsedHarga,
                                    status = status
                                )
                            }
                        }
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = GreenPrimary.copy(alpha = 0.6f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            tanggalLahir = selectedDate.toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = GreenPrimary, fontFamily = UrbanistFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextSecondary, fontFamily = UrbanistFontFamily)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    helperText: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = TextSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceWhite)
                .border(1.2.dp, BorderLight, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = TextPrimary
                ),
                cursorBrush = SolidColor(GreenPrimary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = GreenPrimary
            )
        }
    }
}

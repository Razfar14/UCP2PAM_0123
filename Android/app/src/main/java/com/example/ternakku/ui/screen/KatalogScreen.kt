package com.example.ternakku.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.AnimalPhotoPlaceholder
import com.example.ternakku.ui.components.BottomNavTab
import com.example.ternakku.ui.components.FloatingBottomNav
import com.example.ternakku.ui.components.ProfileLogoutSheet
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.hitungUmurSingkat
import com.example.ternakku.ui.theme.BgCream
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerSoftBg
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.SurfaceWhite
import com.example.ternakku.ui.theme.TextPrimary
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.UrbanistFontFamily
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun KatalogScreen(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: () -> Unit,
    onLogout: () -> Unit
) {
    val username by authViewModel.currentUsername.collectAsState()
    val uiState by hewanViewModel.uiState.collectAsState()
    var showProfileSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (uiState.hewanList.isEmpty()) {
            hewanViewModel.loadHewanList()
        }
    }

    val defaultChips = listOf("Semua", "Sapi", "Kambing", "Domba")
    val dynamicJenis = uiState.hewanList
        .map { it.jenis.trim() }
        .filter { j -> j.isNotBlank() && defaultChips.none { it.equals(j, ignoreCase = true) } }
        .distinct()
    val chipList = defaultChips + dynamicJenis

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ==================== HEADER ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp)
            ) {
                Text(
                    text = "Katalog Ternak",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${uiState.hewanList.size} ekor tercatat",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                // ==================== SEARCH BAR (S dari CRUDS) ====================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceWhite)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Cari",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Cari nama atau jenis hewan",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = TextSecondary
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = TextPrimary
                            ),
                            cursorBrush = SolidColor(GreenPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        Text(
                            text = "Reset",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = GreenPrimary,
                            modifier = Modifier.clickable { hewanViewModel.onSearchQueryChange("") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ==================== FILTER CHIPS ====================
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chipList) { chip ->
                    val isSelected = uiState.selectedJenis.equals(chip, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) GreenPrimary else SurfaceWhite)
                            .clickable { hewanViewModel.onJenisFilterChange(chip) }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = chip,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isSelected) Color.White else TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ==================== ERROR BANNER ====================
            if (!uiState.errorMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DangerSoftBg)
                        .clickable { hewanViewModel.loadHewanList() }
                        .padding(14.dp)
                ) {
                    Text(
                        text = "${uiState.errorMessage}\nKetuk untuk coba muat ulang.",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = DangerRed
                    )
                }
            }

            // ==================== LIST HEWAN ====================
            if (uiState.isLoading && uiState.filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else if (uiState.filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (uiState.searchQuery.isNotBlank() || uiState.selectedJenis != "Semua") {
                                "Tidak ada ternak yang cocok"
                            } else {
                                "Katalog ternak masih kosong"
                            },
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tambahkan data ternak baru melalui tombol + di bawah.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredList, key = { it.id }) { hewan ->
                        KatalogAnimalRow(
                            hewan = hewan,
                            onClick = { onNavigateToDetail(hewan.id) }
                        )
                    }
                }
            }
        }

        // ==================== FLOATING DARK PILL BOTTOM NAV ====================
        FloatingBottomNav(
            activeTab = BottomNavTab.KATALOG,
            onHomeClick = onNavigateToHome,
            onKatalogClick = {},
            onAddClick = onNavigateToAdd,
            onProfileClick = { showProfileSheet = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
        )
    }

    if (showProfileSheet) {
        ProfileLogoutSheet(
            username = username,
            onDismiss = { showProfileSheet = false },
            onLogout = onLogout
        )
    }
}

@Composable
private fun KatalogAnimalRow(
    hewan: Hewan,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimalPhotoPlaceholder(
                jenis = hewan.jenis,
                id = hewan.id,
                iconSize = 34.dp,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hewan.nama,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = hewan.status)
                }

                Text(
                    text = buildString {
                        append(hewan.jenis)
                        append(" · ")
                        append(hitungUmurSingkat(hewan.tanggalLahir))
                        if (!hewan.tanggalLahir.isNullOrBlank()) {
                            append(" · ")
                            append(hewan.tanggalLahir.take(10))
                        }
                    },
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = formatRupiah(hewan.harga),
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary
                )
            }
        }
    }
}

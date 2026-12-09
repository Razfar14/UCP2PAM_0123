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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.hitungUmurSingkat
import com.example.ternakku.ui.theme.BgCream
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerSoftBg
import com.example.ternakku.ui.theme.GreenHeroEnd
import com.example.ternakku.ui.theme.GreenHeroStart
import com.example.ternakku.ui.theme.GreenIconBg
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.HeroSubtitle
import com.example.ternakku.ui.theme.SurfaceWhite
import com.example.ternakku.ui.theme.TextPrimary
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.UrbanistFontFamily
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateToKatalog: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: () -> Unit,
    onLogout: () -> Unit
) {
    val username by authViewModel.currentUsername.collectAsState()
    val uiState by hewanViewModel.uiState.collectAsState()
    var showProfileSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hewanViewModel.loadHewanList()
    }

    val totalTernak = uiState.hewanList.size
    val totalTersedia = uiState.hewanList.count { it.status.equals("tersedia", ignoreCase = true) }
    val totalTerjual = uiState.hewanList.count { it.status.equals("terjual", ignoreCase = true) }

    val greeting = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 11 -> "Selamat Pagi"
            hour < 15 -> "Selamat Siang"
            hour < 18 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    val todayFormatted = remember {
        val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))
        LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp)
        ) {
            // ==================== HEADER + OVERLAPPING STATS ====================
            Box(modifier = Modifier.fillMaxWidth()) {
                // Curved Green Gradient Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Brush.verticalGradient(listOf(GreenHeroStart, GreenHeroEnd)))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(top = 16.dp)
                ) {
                    // Top Bar: Avatar + Refresh/Notification Bell
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { showProfileSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_leaf),
                                contentDescription = "Profil",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite)
                                .clickable { hewanViewModel.loadHewanList() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = "Muat Ulang Data",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "$greeting, ${username ?: "Peternak"}",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = todayFormatted,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = HeroSubtitle
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // 3 Stat Cards overlapping header bottom edge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            label = "Total Ternak",
                            value = totalTernak.toString(),
                            valueColor = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Tersedia",
                            value = totalTersedia.toString(),
                            valueColor = GreenPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Terjual",
                            value = totalTerjual.toString(),
                            valueColor = DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Error notice if API unreachable
            if (!uiState.errorMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 16.dp)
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

            // ==================== KATALOG TERBARU ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Katalog Terbaru",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Lihat semua",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GreenPrimary,
                    modifier = Modifier.clickable(onClick = onNavigateToKatalog)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.isLoading && uiState.hewanList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else if (uiState.hewanList.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(onClick = onNavigateToAdd),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada data ternak",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk di sini atau tombol + untuk menambahkan ternak pertama.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.hewanList.take(8), key = { it.id }) { hewan ->
                        HomeAnimalCard(
                            hewan = hewan,
                            onClick = { onNavigateToDetail(hewan.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ==================== AGENDA HARI INI ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agenda Hari Ini",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Lihat semua",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GreenPrimary,
                    modifier = Modifier.clickable(onClick = onNavigateToKatalog)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val firstAnimalName = uiState.hewanList.firstOrNull()?.nama ?: "Sapi Limousin"
            val secondAnimalType = uiState.hewanList.getOrNull(1)?.jenis ?: "Kambing"

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AgendaTaskCard(
                    title = "Vaksinasi $firstAnimalName",
                    subtitle = "09:00 · Kandang A",
                    onClick = {
                        uiState.hewanList.firstOrNull()?.let { onNavigateToDetail(it.id) }
                            ?: onNavigateToKatalog()
                    }
                )
                AgendaTaskCard(
                    title = "Pemberian pakan $secondAnimalType",
                    subtitle = "07:00 · Kandang B",
                    onClick = {
                        uiState.hewanList.getOrNull(1)?.let { onNavigateToDetail(it.id) }
                            ?: onNavigateToKatalog()
                    }
                )
            }
        }

        // ==================== FLOATING DARK PILL BOTTOM NAV ====================
        FloatingBottomNav(
            activeTab = BottomNavTab.HOME,
            onHomeClick = {},
            onKatalogClick = onNavigateToKatalog,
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
private fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.06f)),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = valueColor
            )
        }
    }
}

@Composable
private fun HomeAnimalCard(
    hewan: Hewan,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(164.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite
    ) {
        Column {
            AnimalPhotoPlaceholder(
                jenis = hewan.jenis,
                id = hewan.id,
                iconSize = 44.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = hewan.nama,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${hewan.jenis} · ${hitungUmurSingkat(hewan.tanggalLahir)}",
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
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GreenPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AgendaTaskCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GreenIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_cal),
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

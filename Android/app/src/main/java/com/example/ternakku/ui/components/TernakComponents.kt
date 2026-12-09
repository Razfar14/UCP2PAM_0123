package com.example.ternakku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.ui.theme.BgCream
import com.example.ternakku.ui.theme.BottomNavDark
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerSoftBg
import com.example.ternakku.ui.theme.EarthEnd
import com.example.ternakku.ui.theme.EarthStart
import com.example.ternakku.ui.theme.GoldEnd
import com.example.ternakku.ui.theme.GoldStart
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.GreenSoftBg
import com.example.ternakku.ui.theme.OliveEnd
import com.example.ternakku.ui.theme.OliveStart
import com.example.ternakku.ui.theme.SageEnd
import com.example.ternakku.ui.theme.SageStart
import com.example.ternakku.ui.theme.SurfaceWhite
import com.example.ternakku.ui.theme.TextPrimary
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.UrbanistFontFamily
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class BottomNavTab {
    HOME, KATALOG
}

/**
 * Floating dark pill bottom navigation bar sesuai desain Figma TernakKU.
 */
@Composable
fun FloatingBottomNav(
    activeTab: BottomNavTab,
    onHomeClick: () -> Unit,
    onKatalogClick: () -> Unit,
    onAddClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(40.dp)),
        shape = RoundedCornerShape(40.dp),
        color = BottomNavDark
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                iconRes = R.drawable.ic_home,
                contentDescription = "Beranda",
                selected = activeTab == BottomNavTab.HOME,
                onClick = onHomeClick
            )
            NavTabItem(
                iconRes = R.drawable.ic_grid,
                contentDescription = "Katalog",
                selected = activeTab == BottomNavTab.KATALOG,
                onClick = onKatalogClick
            )
            NavTabItem(
                iconRes = R.drawable.ic_plus,
                contentDescription = "Tambah Ternak",
                selected = false,
                onClick = onAddClick
            )
            NavTabItem(
                iconRes = R.drawable.ic_user,
                contentDescription = "Profil",
                selected = false,
                onClick = onProfileClick
            )
        }
    }
}

@Composable
private fun NavTabItem(
    iconRes: Int,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(if (selected) SurfaceWhite else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = if (selected) GreenPrimary else Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Badge status "Tersedia" (hijau) / "Terjual" (merah) sesuai desain Figma.
 */
@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isTersedia = status.equals("tersedia", ignoreCase = true)
    val bgColor = if (isTersedia) GreenSoftBg else DangerSoftBg
    val textColor = if (isTersedia) GreenPrimary else DangerRed
    val label = if (isTersedia) "Tersedia" else "Terjual"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = textColor
        )
    }
}

/**
 * Mengembalikan pasangan warna gradasi card sesuai jenis hewan dan id.
 */
fun animalGradientColors(jenis: String, id: Int): List<Color> {
    val normalized = jenis.trim().lowercase()
    return when {
        normalized.contains("kambing") -> listOf(GoldStart, GoldEnd)
        normalized.contains("domba") -> listOf(SageStart, SageEnd)
        normalized.contains("sapi") && id % 2 == 0 -> listOf(EarthStart, EarthEnd)
        normalized.contains("sapi") -> listOf(OliveStart, OliveEnd)
        else -> when (id % 4) {
            0 -> listOf(OliveStart, OliveEnd)
            1 -> listOf(GoldStart, GoldEnd)
            2 -> listOf(SageStart, SageEnd)
            else -> listOf(EarthStart, EarthEnd)
        }
    }
}

@Composable
fun AnimalPhotoPlaceholder(
    jenis: String,
    id: Int,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Brush.verticalGradient(animalGradientColors(jenis, id))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_leaf),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.42f),
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Format angka harga ke format Rupiah: "Rp 28.500.000"
 */
fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

/**
 * Menghitung umur dalam bulan dari tanggal lahir format YYYY-MM-DD.
 */
fun hitungUmurSingkat(tanggalLahir: String?): String {
    if (tanggalLahir.isNullOrBlank()) return "Baru tercatat"
    return try {
        val birthDate = LocalDate.parse(tanggalLahir.take(10))
        val now = LocalDate.now()
        val months = ChronoUnit.MONTHS.between(birthDate, now)
        when {
            months < 0 -> tanggalLahir.take(10)
            months == 0L -> "< 1 bln"
            else -> "$months bln"
        }
    } catch (_: Exception) {
        tanggalLahir
    }
}

/**
 * BottomSheet profil pengguna & tombol Logout ketika tab Profil pada Bottom Nav ditekan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileLogoutSheet(
    username: String?,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(GreenSoftBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_leaf),
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = username ?: "Pengguna TernakKU",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sesi aktif terproteksi autentikasi JWT",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BgCream
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Status Autentikasi",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    StatusBadge(status = "tersedia")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    onDismiss()
                    onLogout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerSoftBg,
                    contentColor = DangerRed
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = "Keluar Akun (Logout)",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

package com.rasti.skytune.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rasti.skytune.ui.theme.InkText
import com.rasti.skytune.ui.theme.PrimaryCoral
import com.rasti.skytune.ui.theme.TertiaryYellow

@Composable
fun MascotWithHeadphone(modifier: Modifier = Modifier) {
    // Animasi naik turun (bobbing)
    val infiniteTransition = rememberInfiniteTransition(label = "bobbing")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.size(width = 260.dp, height = 150.dp)) {
            val blockSize = size.width / 30f // Ukuran grid pixel

            fun drawBlock(x: Int, y: Int, w: Int, h: Int, color: Color) {
                drawRect(
                    color = color,
                    topLeft = Offset(x * blockSize, y * blockSize + offsetY),
                    size = Size(w * blockSize, h * blockSize)
                )
            }

            fun drawLineBlock(x: Float, y: Float, w: Float, h: Float, color: Color) {
                drawRect(
                    color = color,
                    topLeft = Offset(x * blockSize, y * blockSize + offsetY),
                    size = Size(w * blockSize, h * blockSize)
                )
            }

            // ================= KUCING (KIRI) =================
            val catBaseX = 2
            // Telinga
            drawBlock(catBaseX + 1, 5, 2, 2, InkText)
            drawBlock(catBaseX + 7, 5, 2, 2, InkText)
            // Kepala
            drawBlock(catBaseX, 7, 10, 8, InkText)
            // Wajah Putih
            drawBlock(catBaseX + 1, 9, 8, 6, Color.White)
            // Mata
            drawBlock(catBaseX + 2, 10, 1, 2, InkText)
            drawBlock(catBaseX + 7, 10, 1, 2, InkText)
            // Pipi Pink
            drawBlock(catBaseX + 1, 12, 2, 1, PrimaryCoral)
            drawBlock(catBaseX + 7, 12, 2, 1, PrimaryCoral)
            // Hidung
            drawBlock(catBaseX + 4, 12, 2, 1, PrimaryCoral)
            // Badan
            drawBlock(catBaseX + 1, 15, 8, 4, InkText)
            // Kaki Putih
            drawBlock(catBaseX + 2, 18, 2, 2, Color.White)
            drawBlock(catBaseX + 6, 18, 2, 2, Color.White)

            // ================= ANJING (KANAN) =================
            val dogBaseX = 18
            // Telinga
            drawBlock(dogBaseX - 1, 8, 2, 4, Color(0xFFa88a86))
            drawBlock(dogBaseX + 9, 8, 2, 4, Color(0xFFa88a86))
            // Kepala
            drawBlock(dogBaseX, 7, 10, 8, Color(0xFFF5EFE6))
            // Bercak Mata
            drawBlock(dogBaseX, 8, 3, 3, Color(0xFFa88a86))
            // Mata
            drawBlock(dogBaseX + 1, 9, 1, 1, InkText)
            // Mata Kedip (Kanan)
            drawLineBlock(dogBaseX + 7f, 9.5f, 1f, 0.3f, InkText)
            drawLineBlock(dogBaseX + 7f, 10.2f, 1f, 0.3f, InkText)
            // Hidung & Lidah
            drawBlock(dogBaseX + 4, 11, 2, 1, InkText)
            drawBlock(dogBaseX + 4, 12, 2, 2, PrimaryCoral)
            // Badan
            drawBlock(dogBaseX + 1, 15, 8, 4, Color(0xFFF5EFE6))
            // Kaki
            drawBlock(dogBaseX + 2, 18, 2, 2, Color.White)
            drawBlock(dogBaseX + 6, 18, 2, 2, Color.White)

            // ================= HEADPHONE =================
            // Band atas (melengkung)
            val headbandColor = InkText
            drawLineBlock(catBaseX + 1f, 4f, 1f, 1f, headbandColor)
            drawLineBlock(catBaseX + 2f, 3f, 1f, 1f, headbandColor)
            drawLineBlock(catBaseX + 3f, 2f, 3f, 1f, headbandColor) // Atas kiri
            drawLineBlock(catBaseX + 6f, 1f, 4f, 1f, headbandColor) // Tengah atas
            drawLineBlock(catBaseX + 10f, 2f, 3f, 1f, headbandColor) // Atas kanan
            drawLineBlock(catBaseX + 13f, 3f, 1f, 1f, headbandColor)
            drawLineBlock(catBaseX + 14f, 4f, 1f, 1f, headbandColor)
            drawLineBlock(catBaseX + 15f, 5f, 1f, 1f, headbandColor)
            drawLineBlock(catBaseX + 16f, 6f, 1f, 1f, headbandColor)

            // Penyangga headphone kucing (kiri)
            drawBlock(catBaseX - 1, 8, 1, 4, InkText)
            drawBlock(catBaseX - 2, 9, 1, 2, PrimaryCoral) // Bantalan merah

            // Penyangga headphone anjing (kanan)
            drawBlock(dogBaseX + 10, 8, 1, 4, InkText)
            drawBlock(dogBaseX + 11, 9, 1, 2, PrimaryCoral) // Bantalan merah

            // ================= KABEL (Y-SHAPE) =================
            val wireColor = InkText
            // Kabel dari kucing
            drawLineBlock(catBaseX + 4.5f, 16f, 0.5f, 1f, wireColor)
            drawLineBlock(catBaseX + 4.5f, 17f, 1f, 0.5f, wireColor)
            drawLineBlock(catBaseX + 5.5f, 17.5f, 1f, 0.5f, wireColor)
            // Kabel dari anjing
            drawLineBlock(dogBaseX + 4.5f, 16f, 0.5f, 1f, wireColor)
            drawLineBlock(dogBaseX + 3.5f, 17f, 1f, 0.5f, wireColor)
            drawLineBlock(dogBaseX + 2.5f, 17.5f, 1f, 0.5f, wireColor)

            // Kabel menyatu ke tengah
            drawLineBlock(catBaseX + 6.5f, 18f, 1f, 0.5f, wireColor)
            drawLineBlock(dogBaseX - 2.5f, 18f, 1f, 0.5f, wireColor)
            drawLineBlock(14.5f, 18.5f, 1f, 1f, wireColor) // Ujung kabel tengah

            // ================= VISUALIZER / EQUALIZER =================
            val eqX = 14.5f
            val eqY = 15f
            drawLineBlock(eqX - 1.5f, eqY + 1f, 0.7f, 2f, PrimaryCoral) // Merah
            drawLineBlock(eqX, eqY, 0.7f, 3f, TertiaryYellow)          // Kuning
            drawLineBlock(eqX + 1.5f, eqY + 1.5f, 0.7f, 1.5f, InkText) // Hitam
        }

        // Label BPM di bawah maskot
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(2.dp, InkText, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "◆ BEAT 120 BPM • SIRKEL AKTIF",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = InkText
            )
        }
    }
}
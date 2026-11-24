package com.rasti.skytune.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.ui.theme.CreamBackground
import com.rasti.skytune.ui.theme.InkText
import com.rasti.skytune.ui.theme.PrimaryCoral

class SongWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val song = WidgetState.currentSong
        val sender = WidgetState.senderName

        var coverBitmap: Bitmap? = null
        if (song != null && song.coverUrl.isNotEmpty()) {
            val request = ImageRequest.Builder(context)
                .data(song.coverUrl)
                .allowHardware(false) // Wajib false untuk Glance
                .build()
            val result = context.imageLoader.execute(request)
            if (result is SuccessResult) {
                coverBitmap = result.drawable.toBitmap()
            }
        }

        provideContent {
            WidgetContent(song, sender, coverBitmap)
        }
    }
}

@Composable
fun WidgetContent(song: Song?, sender: String, coverBitmap: Bitmap?) {
    // Ambil nilai Integer dari Color milikmu
    val creamBg = CreamBackground.value.toLong().toInt() // Konversi aman dari Compose Color ke Int
    val inkBlack = InkText.value.toLong().toInt()
    val primaryCoral = PrimaryCoral.value.toLong().toInt()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(creamBg)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (song == null) {
            Text(
                text = "Belum ada lagu",
                style = TextStyle(color = ColorProvider(inkBlack), fontSize = 14.sp)
            )
        } else {
            Text(
                text = "Dari: $sender",
                style = TextStyle(
                    color = ColorProvider(primaryCoral),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(8.dp))

            // Tampilkan Cover
            if (coverBitmap != null) {
                Image(
                    provider = ImageProvider(coverBitmap),
                    contentDescription = "Cover Lagu",
                    modifier = GlanceModifier
                        .size(120.dp)
                        .background(inkBlack)
                        .padding(4.dp)
                )
            } else {
                Box(
                    modifier = GlanceModifier
                        .size(120.dp)
                        .background(inkBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No Image", style = TextStyle(color = ColorProvider(creamBg)))
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Text(
                text = song.title,
                style = TextStyle(
                    color = ColorProvider(inkBlack),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = song.artist,
                style = TextStyle(color = ColorProvider(inkBlack), fontSize = 12.sp),
                maxLines = 1
            )
        }
    }
}
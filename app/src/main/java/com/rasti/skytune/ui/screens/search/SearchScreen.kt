package com.rasti.skytune.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.di.AppContainer
import com.rasti.skytune.ui.components.PixelTextField
import com.rasti.skytune.ui.theme.CreamBackground
import com.rasti.skytune.ui.theme.InkText
import com.rasti.skytune.ui.theme.PrimaryCoral
import com.rasti.skytune.ui.theme.SecondaryBlue

@Composable
fun SearchScreen(
    appContainer: AppContainer,
    onSongClick: (Song) -> Unit = {}
) {
    // Setup ViewModel secara manual tanpa Hilt
    val viewModel: SearchViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(appContainer.musicRepository) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Cari Lagu",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = InkText,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        PixelTextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.searchSongs(it) // Panggil API setiap kali ngetik
            },
            placeholder = "Ketik judul lagu atau artis...",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {
            is SearchUiState.Idle -> {
                Text("Sumber: iTunes", fontSize = 12.sp, color = InkText.copy(alpha = 0.5f))
            }
            is SearchUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            is SearchUiState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error)
            }
            is SearchUiState.Success -> {
                Text("Sumber: iTunes", fontSize = 12.sp, color = InkText.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.songs) { song ->
                        SongCard(song = song, onClick = { onSongClick(song) })
                    }
                }
            }
        }
    }
}

@Composable
fun SongCard(song: Song, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.coverUrl,
                contentDescription = "Cover ${song.title}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InkText,
                    maxLines = 1
                )
                Text(
                    text = song.artist,
                    fontSize = 14.sp,
                    color = InkText.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
            Text(
                text = "Kirim",
                color = SecondaryBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
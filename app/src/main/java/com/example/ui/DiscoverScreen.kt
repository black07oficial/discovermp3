package com.example.ui

import android.widget.Space
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Song
import com.example.data.FavoritesList
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.ActiveBlue
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LightSurface
import com.example.ui.theme.SlateGrey
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DiscoverScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val allSongs by viewModel.allSongs.collectAsState()
    val popularSongs by viewModel.popularSongs.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeBottomNav by viewModel.activeBottomNav.collectAsState()
    val selectedSong by viewModel.selectedSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val favoritesLists by viewModel.favoritesLists.collectAsState()
    var selectedFavoritesList by remember { mutableStateOf<com.example.data.FavoritesList?>(null) }
    var showAddToListDialogForSong by remember { mutableStateOf<Song?>(null) }
    var showCreateNewListDialog by remember { mutableStateOf(false) }
    var newListNameText by remember { mutableStateOf("") }

    var showSearchRow by remember { mutableStateOf(false) }

    var selectedAlbumName by remember { mutableStateOf<String?>(null) }
    var selectedArtistName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeTab) {
        selectedAlbumName = null
        selectedArtistName = null
    }

    LaunchedEffect(activeBottomNav) {
        selectedFavoritesList = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 90.dp) // Leave space for bottom nav
        ) {
            // Header Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSearchRow) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Pesquisar músicas...", color = SlateGrey) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkCharcoal,
                            unfocusedBorderColor = SlateGrey,
                            focusedTextColor = DarkCharcoal,
                            unfocusedTextColor = DarkCharcoal
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_field"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { showSearchRow = false }
                        ),
                        trailingIcon = {
                            IconButton(onClick = { 
                                viewModel.setSearchQuery("")
                                showSearchRow = false 
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search", tint = DarkCharcoal)
                            }
                        }
                    )
                } else {
                    Text(
                        text = "Discover",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkCharcoal
                        )
                    )

                    IconButton(
                        onClick = { showSearchRow = true },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("discover_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search songs",
                            tint = DarkCharcoal,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Categories list (Overview, Songs, Albums, Artists)
            if (activeBottomNav != "favorites") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    val tabs = listOf("Overview", "Songs", "Albums", "Artists")
                    tabs.forEach { tab ->
                        val isActive = tab == activeTab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.setActiveTab(tab) }
                                .testTag("tab_$tab")
                        ) {
                            Text(
                                text = tab,
                                fontSize = 15.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isActive) DarkCharcoal else SlateGrey
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Gold Accent Indicator
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(1.5.dp))
                                    .background(if (isActive) GoldAccent else Color.Transparent)
                            )
                        }
                    }
                }
            }

            // Filter songs based on current bottom navigation selection and search query
            val filteredSongs = remember(allSongs, activeBottomNav, searchQuery, activeTab) {
                var list = allSongs
                
                // Bottom navigation tab filters
                list = when (activeBottomNav) {
                    "favorites" -> list.filter { it.isFavorite }
                    "downloads" -> list.filter { it.isDownloaded }
                    else -> list
                }

                // Category filters
                if (activeTab != "Overview") {
                    // Let's keep it simple. If we click Songs / Albums / Artists we can order or highlight
                    // Or simulate filtering for secondary categories!
                    // If Songs is clicked, show list. If Albums, show group mockup. If Artists, group by artists.
                }

                // Search query filters
                if (searchQuery.isNotEmpty()) {
                    list = list.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.artist.contains(searchQuery, ignoreCase = true)
                    }
                }
                list
            }

            if (activeBottomNav == "favorites") {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp)
                ) {
                    val currentList = selectedFavoritesList
                    if (currentList != null) {
                        // Header Back Button
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp)
                                    .clickable { selectedFavoritesList = null },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar",
                                    tint = DarkCharcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Voltar para Listas",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCharcoal
                                )
                            }
                        }

                        // Playlist Header Title
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentList.name,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Lista de Favoritos",
                                        fontSize = 12.sp,
                                        color = SlateGrey
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteFavoritesList(currentList.id)
                                        selectedFavoritesList = null
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Deletar lista",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }

                        // Songs
                        val listSongIds = if (currentList.songIdsString.isEmpty()) {
                            emptyList()
                        } else {
                            currentList.songIdsString.split(",").mapNotNull { it.toIntOrNull() }
                        }
                        val listSongs = allSongs.filter { listSongIds.contains(it.id) }

                        if (listSongs.isEmpty()) {
                            item {
                                EmptyStateView(message = "Nenhuma música nesta lista ainda.")
                            }
                        } else {
                            items(listSongs) { song ->
                                TopSongItem(
                                    song = song,
                                    isSelected = selectedSong?.id == song.id,
                                    isPlaying = isPlaying && selectedSong?.id == song.id,
                                    onClick = { viewModel.selectSong(song) },
                                    onOptionsClick = {
                                        viewModel.removeSongFromFavoritesList(currentList, song.id)
                                        // Update state reference immediately
                                        val updated = favoritesLists.firstOrNull { it.id == currentList.id }
                                        selectedFavoritesList = updated
                                    }
                                )
                            }
                        }
                    } else {
                        // All lists
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Minhas Listas",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal
                                    )
                                )

                                Button(
                                    onClick = { showCreateNewListDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Nova Lista", tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Nova Lista", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (favoritesLists.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.FavoriteBorder,
                                            contentDescription = null,
                                            tint = SlateGrey,
                                            modifier = Modifier.size(60.dp)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "Crie a sua primeira lista de favoritos!",
                                            color = DarkCharcoal,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Button(
                                            onClick = { showCreateNewListDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                                        ) {
                                            Text("Criar Nova Lista", color = Color.White)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(favoritesLists) { favList ->
                                val listSongIds = if (favList.songIdsString.isEmpty()) {
                                    emptyList()
                                } else {
                                    favList.songIdsString.split(",").mapNotNull { it.toIntOrNull() }
                                }
                                val listSongs = allSongs.filter { listSongIds.contains(it.id) }
                                val firstSong = listSongs.firstOrNull()
                                val coverName = firstSong?.coverResName ?: "img_cover_ekon_1779571199004"

                                AlbumListItem(
                                    albumName = favList.name,
                                    artistName = "Lista de favoritos",
                                    coverResName = coverName,
                                    trackCount = listSongIds.size,
                                    onClick = { selectedFavoritesList = favList }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp)
                ) {
                    when (activeTab) {
                        "Albums" -> {
                            val albumName = selectedAlbumName
                            if (albumName != null) {
                                // Header Back Button
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 8.dp)
                                            .clickable { selectedAlbumName = null },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Voltar",
                                            tint = DarkCharcoal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Voltar para Álbuns",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                    }
                                }

                                // Album Header Title Custom Layout
                                item {
                                    Text(
                                        text = albumName,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        ),
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                    )
                                }

                                // Songs in Album
                                val albumSongs = filteredSongs.filter { it.album == albumName }
                                if (albumSongs.isEmpty()) {
                                    item {
                                        EmptyStateView(message = "Nenhuma música neste álbum.")
                                    }
                                } else {
                                    items(albumSongs) { song ->
                                        TopSongItem(
                                            song = song,
                                            isSelected = selectedSong?.id == song.id,
                                            isPlaying = isPlaying && selectedSong?.id == song.id,
                                            onClick = { viewModel.selectSong(song) },
                                            onOptionsClick = { showAddToListDialogForSong = song }
                                        )
                                    }
                                }
                            } else {
                                // GROUP BY ALBUM
                                val albums = filteredSongs.groupBy { it.album }
                                if (albums.isEmpty()) {
                                    item {
                                        EmptyStateView(message = "Nenhum álbum encontrado.")
                                    }
                                } else {
                                    item {
                                        Text(
                                            text = "Álbuns Disponíveis",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DarkCharcoal
                                            ),
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                        )
                                    }

                                    val albumList = albums.keys.toList()
                                    items(albumList) { albumKey ->
                                        val firstSong = albums[albumKey]?.firstOrNull()
                                        val trackCount = albums[albumKey]?.size ?: 0
                                        val coverName = firstSong?.coverResName ?: "img_cover_ekon_1779571199004"
                                        
                                        AlbumListItem(
                                            albumName = albumKey,
                                            artistName = firstSong?.artist ?: "Unknown Artist",
                                            coverResName = coverName,
                                            trackCount = trackCount,
                                            onClick = { selectedAlbumName = albumKey }
                                        )
                                    }
                                }
                            }
                        }
                        "Artists" -> {
                            val artistName = selectedArtistName
                            if (artistName != null) {
                                // Header Back Button
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 8.dp)
                                            .clickable { selectedArtistName = null },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Voltar",
                                            tint = DarkCharcoal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Voltar para Artistas",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                    }
                                }

                                // Artist Header Title
                                item {
                                    Text(
                                        text = artistName,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        ),
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                    )
                                }

                                // Songs by Artist
                                val artistSongs = filteredSongs.filter { it.artist == artistName }
                                if (artistSongs.isEmpty()) {
                                    item {
                                        EmptyStateView(message = "Nenhuma música deste artista.")
                                    }
                                } else {
                                    items(artistSongs) { song ->
                                        TopSongItem(
                                            song = song,
                                            isSelected = selectedSong?.id == song.id,
                                            isPlaying = isPlaying && selectedSong?.id == song.id,
                                            onClick = { viewModel.selectSong(song) },
                                            onOptionsClick = { showAddToListDialogForSong = song }
                                        )
                                    }
                                }
                            } else {
                                // GROUP BY ARTIST
                                val artists = filteredSongs.groupBy { it.artist }
                                if (artists.isEmpty()) {
                                    item {
                                        EmptyStateView(message = "Nenhum artista encontrado.")
                                    }
                                } else {
                                    item {
                                        Text(
                                            text = "Artistas Populares",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DarkCharcoal
                                            ),
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                        )
                                    }

                                    val artistList = artists.keys.toList()
                                    items(artistList) { artistKey ->
                                        val firstSong = artists[artistKey]?.firstOrNull()
                                        val trackCount = artists[artistKey]?.size ?: 0
                                        val coverName = firstSong?.coverResName ?: "img_cover_ekon_1779571199004"
                                        
                                        ArtistListItem(
                                            artistName = artistKey,
                                            coverResName = coverName,
                                            trackCount = trackCount,
                                            onClick = { selectedArtistName = artistKey }
                                        )
                                    }
                                }
                            }
                        }
                        else -> { // Overview or Songs
                            // POPULAR THIS WEEK (Only visible in Homepage Overview, when no specific search is active)
                            if (activeBottomNav == "home" && searchQuery.isEmpty() && activeTab == "Overview") {
                                item {
                                    Text(
                                        text = "Popular This Week",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        ),
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                    )
                                }

                                item {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        items(popularSongs) { song ->
                                            PopularSongCard(
                                                song = song,
                                                isPlaying = isPlaying && selectedSong?.id == song.id,
                                                onClick = { viewModel.selectSong(song) },
                                                onFavoriteClick = { showAddToListDialogForSong = song }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            // SONGS heading
                            item {
                                val listTitle = when (activeBottomNav) {
                                    "downloads" -> "Baixadas"
                                    else -> "Top Songs"
                                }
                                Text(
                                    text = listTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal
                                    ),
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                                )
                            }

                            if (filteredSongs.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        message = when (activeBottomNav) {
                                            "downloads" -> "Nenhuma música baixada ainda."
                                            else -> "Nenhuma música encontrada."
                                        }
                                    )
                                }
                            } else {
                                items(filteredSongs) { song ->
                                    TopSongItem(
                                        song = song,
                                        isSelected = selectedSong?.id == song.id,
                                        isPlaying = isPlaying && selectedSong?.id == song.id,
                                        onClick = { viewModel.selectSong(song) },
                                        onOptionsClick = { showAddToListDialogForSong = song }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mini controller if music playing
        selectedSong?.let { song ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 85.dp)
            ) {
                MiniPlayer(
                    song = song,
                    isPlaying = isPlaying,
                    onPlayPause = { viewModel.togglePlayPause() },
                    onClick = { viewModel.setScreen("NowPlaying") }
                )
            }
        }

        // Play Random (Tocar Aleatório) Floating Action Button - only visible on Songs tab
        if (activeTab == "Songs" && activeBottomNav == "home") {
            ExtendedFloatingActionButton(
                onClick = { viewModel.playRandom() },
                containerColor = GoldAccent,
                contentColor = Color.White,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Tocar Aleatório"
                    )
                },
                text = {
                    Text(
                        text = "Tocar Aleatório",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 24.dp,
                        bottom = if (selectedSong != null) 160.dp else 95.dp
                    )
                    .testTag("shuffle_play_fab")
            )
        }

        // Floating Bottom Navigation Bar (matches mockup perfectly)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            FloatingBottomNav(
                activeNav = activeBottomNav,
                onNavClick = { viewModel.setActiveBottomNav(it) },
                onScanClick = { viewModel.scanLocalMp3s() }
            )
        }

        // Add to List Dialog
        if (showAddToListDialogForSong != null) {
            val targetSong = showAddToListDialogForSong!!
            AlertDialog(
                onDismissRequest = { showAddToListDialogForSong = null },
                containerColor = Color.White,
                title = {
                    Text(
                        text = "Favoritos / Listas",
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Selecione uma lista de favoritos:",
                            fontSize = 13.sp,
                            color = SlateGrey
                        )

                        if (favoritesLists.isEmpty()) {
                            Text(
                                text = "Nenhuma lista criada ainda.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkCharcoal,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 180.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                favoritesLists.forEach { fList ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(LightSurface)
                                            .clickable {
                                                viewModel.addSongToFavoritesList(fList, targetSong)
                                                showAddToListDialogForSong = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = Color.Red,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = fList.name,
                                            color = DarkCharcoal,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = LightSurface, thickness = 1.dp)

                        Text(
                            text = "Ou crie uma nova lista de favoritos:",
                            fontSize = 13.sp,
                            color = SlateGrey
                        )

                        var localListNameText by remember { mutableStateOf("") }
                        OutlinedTextField(
                            value = localListNameText,
                            onValueChange = { localListNameText = it },
                            placeholder = { Text("Nome da nova lista", fontSize = 14.sp, color = SlateGrey) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = SlateGrey,
                                focusedTextColor = DarkCharcoal,
                                unfocusedTextColor = DarkCharcoal
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_new_list_name_field")
                        )

                        Button(
                            onClick = {
                                if (localListNameText.isNotBlank()) {
                                    viewModel.createFavoritesList(localListNameText, targetSong)
                                    showAddToListDialogForSong = null
                                }
                            },
                            enabled = localListNameText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                disabledContainerColor = SlateGrey
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_create_and_add_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Criar e Adicionar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showAddToListDialogForSong = null },
                        modifier = Modifier.testTag("dialog_cancel_btn")
                    ) {
                        Text("Cancelar", color = DarkCharcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Create New List Dialog
        if (showCreateNewListDialog) {
            AlertDialog(
                onDismissRequest = { showCreateNewListDialog = false },
                containerColor = Color.White,
                title = {
                    Text(
                        text = "Nova Lista de Favoritos",
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                },
                text = {
                    OutlinedTextField(
                        value = newListNameText,
                        onValueChange = { newListNameText = it },
                        placeholder = { Text("Nome da lista", color = SlateGrey) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = SlateGrey,
                            focusedTextColor = DarkCharcoal,
                            unfocusedTextColor = DarkCharcoal
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("new_list_name_field")
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newListNameText.isNotBlank()) {
                                viewModel.createFavoritesList(newListNameText)
                                newListNameText = ""
                                showCreateNewListDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        enabled = newListNameText.isNotBlank(),
                        modifier = Modifier.testTag("create_list_confirm_btn")
                    ) {
                        Text("Criar", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showCreateNewListDialog = false },
                        modifier = Modifier.testTag("cancel_create_list_btn")
                    ) {
                        Text("Cancelar", color = DarkCharcoal)
                    }
                }
            )
        }
    }
}

@Composable
fun PopularSongCard(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(song.coverResName) {
        val resId = context.resources.getIdentifier(song.coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    Card(
        modifier = Modifier
            .width(220.dp)
            .height(260.dp)
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .testTag("popular_card_${song.id}"),
        shape = RoundedCornerShape(26.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic Gradient backdrop for captions
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 180f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Small artist caption
                Text(
                    text = song.artist,
                    color = Color.White.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Action Row (white play icon + metrics)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // White round play button with Dark icon
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .shadow(2.dp, CircleShape)
                            .background(Color.White, CircleShape)
                            .clickable { onClick() }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = DarkCharcoal,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Metrics (Download, Favorite)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Downloads",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "243",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(12.dp)
                                .background(Color.White.copy(alpha = 0.3f))
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFavoriteClick() }
                        ) {
                            Icon(
                                imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorites",
                                tint = if (song.isFavorite) Color.Red else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (song.isFavorite) "194" else "193",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopSongItem(
    song: Song,
    isSelected: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(song.coverResName) {
        val resId = context.resources.getIdentifier(song.coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) LightSurface else Color.Transparent)
            .clickable { onClick() }
            .padding(8.dp)
            .testTag("song_item_${song.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail square with cover art
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Miniature blur overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Titles and Played stats
        Column(modifier = Modifier.weight(1.0f)) {
            Text(
                text = song.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkCharcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = song.artist,
                    fontSize = 12.sp,
                    color = SlateGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(modifier = Modifier.size(3.dp).background(SlateGrey, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                val formattedPlayCount = NumberFormat.getNumberInstance(Locale.US).format(song.playCount)
                Text(
                    text = "$formattedPlayCount Played",
                    fontSize = 12.sp,
                    color = SlateGrey
                )
            }
        }

        // Action Options horizontal double dot (looks like `..` custom menu button)
        IconButton(
            onClick = onOptionsClick,
            modifier = Modifier.width(36.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(DarkCharcoal, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(DarkCharcoal, CircleShape)
                )
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(song.coverResName) {
        val resId = context.resources.getIdentifier(song.coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("mini_player"),
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = song.title,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = song.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onPlayPause) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play Close Control",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingBottomNav(
    activeNav: String,
    onNavClick: (String) -> Unit,
    onScanClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(12.dp, RoundedCornerShape(34.dp))
            .testTag("floating_bottom_nav"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(34.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home / Music Note
            IconButton(
                onClick = { onNavClick("home") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Discover",
                    tint = if (activeNav == "home") DarkCharcoal else SlateGrey,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Favorites / Heart
            IconButton(
                onClick = { onNavClick("favorites") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorites",
                    tint = if (activeNav == "favorites") Color.Red else SlateGrey,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Downloads / Bracket Arrow
            IconButton(
                onClick = { onNavClick("downloads") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = "Downloads",
                    tint = if (activeNav == "downloads") ActiveBlue else SlateGrey,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Settings scan trigger
            val context = LocalContext.current
            val isApi33 = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU

            val storagePermission = if (isApi33) {
                android.Manifest.permission.READ_MEDIA_AUDIO
            } else {
                android.Manifest.permission.READ_EXTERNAL_STORAGE
            }

            val notificationPermission = if (isApi33) {
                android.Manifest.permission.POST_NOTIFICATIONS
            } else {
                null
            }

            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { perms: Map<String, Boolean> ->
                val storageGranted = perms[storagePermission] ?: false
                if (storageGranted) {
                    onScanClick()
                }
            }

            var showSettingsDialog by remember { mutableStateOf(false) }
            IconButton(
                onClick = { showSettingsDialog = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Sync MP3s",
                    tint = SlateGrey,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (showSettingsDialog) {
                AlertDialog(
                    onDismissRequest = { showSettingsDialog = false },
                    title = { Text("Configurações do Leitor", fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text("Sincronizar arquivos .mp3 físicos da memória do celular, preenchendo o leitor com as suas faixas instaladas.")
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val storageGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                                        context,
                                        storagePermission
                                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                                    val notifGranted = notificationPermission?.let {
                                        androidx.core.content.ContextCompat.checkSelfPermission(
                                            context,
                                            it
                                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                    } ?: true

                                    if (storageGranted && notifGranted) {
                                        onScanClick()
                                    } else {
                                        val reqList = mutableListOf(storagePermission)
                                        if (notificationPermission != null && !notifGranted) {
                                            reqList.add(notificationPermission)
                                        }
                                        launcher.launch(reqList.toTypedArray())
                                    }
                                    showSettingsDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkCharcoal),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Escanear Memória Local", color = Color.White)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSettingsDialog = false }) {
                            Text("Fechar", color = DarkCharcoal)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.MusicVideo,
            contentDescription = "Empty",
            tint = SlateGrey,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            color = SlateGrey,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun AlbumListItem(
    albumName: String,
    artistName: String,
    coverResName: String,
    trackCount: Int,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(coverResName) {
        val resId = context.resources.getIdentifier(coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp)
            .testTag("album_item_$albumName"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail square with cover art
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = albumName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Titles and Track count
        Column(modifier = Modifier.weight(1.0f)) {
            Text(
                text = albumName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkCharcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = artistName,
                fontSize = 12.sp,
                color = SlateGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (trackCount == 1) "1 faixa" else "$trackCount faixas",
                fontSize = 11.sp,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open Album",
            tint = SlateGrey,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun ArtistListItem(
    artistName: String,
    coverResName: String,
    trackCount: Int,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(coverResName) {
        val resId = context.resources.getIdentifier(coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp)
            .testTag("artist_item_$artistName"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round Avatar matching Spotify’s Artist avatar
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = artistName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Artist details
        Column(modifier = Modifier.weight(1.0f)) {
            Text(
                text = artistName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkCharcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (trackCount == 1) "1 música" else "$trackCount músicas",
                fontSize = 12.sp,
                color = SlateGrey
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open Artist",
            tint = SlateGrey,
            modifier = Modifier.size(20.dp)
        )
    }
}

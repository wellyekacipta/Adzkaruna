package com.example.doaharianmuslimin.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.DoaRepository
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.model.Doa
import com.example.doaharianmuslimin.data.model.DoaCategory
import com.example.doaharianmuslimin.ui.components.DoaDetailBottomSheet
import com.example.doaharianmuslimin.ui.theme.AccentGold
import com.example.doaharianmuslimin.ui.theme.PrimaryTosca

data class TopicItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val matchingCategory: DoaCategory? = null,
    val keyword: String? = null
)

private fun iconForCategory(category: DoaCategory): ImageVector = when (category) {
    DoaCategory.TIDUR -> Icons.Default.Bedtime
    DoaCategory.KAMAR_MANDI -> Icons.Default.MeetingRoom
    DoaCategory.WUDHU -> Icons.Default.WaterDrop
    DoaCategory.PAKAIAN -> Icons.Default.Checkroom
    DoaCategory.RUMAH -> Icons.Default.Home
    DoaCategory.MASJID -> Icons.Default.Mosque
    DoaCategory.ADZAN -> Icons.Default.NotificationsActive
    DoaCategory.MAKAN -> Icons.Default.Restaurant
    DoaCategory.PUASA -> Icons.Default.Schedule
    DoaCategory.RAMADHAN -> Icons.Default.NightsStay
    DoaCategory.HARI_RAYA -> Icons.Default.Celebration
    DoaCategory.ANGIN_PETIR_HUJAN -> Icons.Default.Thunderstorm
    DoaCategory.PENGANTIN -> Icons.Default.Favorite
    DoaCategory.SAKIT -> Icons.Default.Healing
    DoaCategory.ORANG_SAKIT -> Icons.Default.LocalHospital
    DoaCategory.SAKARATULMAUT -> Icons.Default.HourglassBottom
    DoaCategory.JENAZAH -> Icons.AutoMirrored.Filled.MenuBook
    DoaCategory.KESEDIHAN_KESULITAN -> Icons.Default.MoodBad
    DoaCategory.MENYENANGKAN_MENYEDIHKAN -> Icons.Default.SyncAlt
    DoaCategory.UTANG_HARTA -> Icons.Default.AccountBalanceWallet
    DoaCategory.SAFAR -> Icons.Default.FlightTakeoff
    DoaCategory.SETAN_DAJAL -> Icons.Default.Shield
    DoaCategory.AKHLAK_MULIA -> Icons.Default.AutoAwesome
    DoaCategory.SURGA_NERAKA -> Icons.Default.WbSunny
    DoaCategory.ORANG_TUA -> Icons.Default.People
    DoaCategory.ISTRI_ANAK -> Icons.Default.FamilyRestroom
    DoaCategory.ANAK_BARU_LAHIR -> Icons.Default.ChildCare
    DoaCategory.KETEGUHAN_HATI -> Icons.Default.Psychology
    DoaCategory.AMPUNAN_RAHMAT -> Icons.Default.VolunteerActivism
    DoaCategory.KEMUSYRIKAN -> Icons.Default.Warning
    DoaCategory.EMPAT_PERKARA -> Icons.Default.Security
    DoaCategory.KECELAKAAN_KEMATIAN -> Icons.Default.ReportProblem
    DoaCategory.ILMU -> Icons.Default.School
    DoaCategory.KEBAIKAN -> Icons.Default.ThumbUp
    DoaCategory.PERLINDUNGAN_KEBURUKAN -> Icons.Default.GppGood
    DoaCategory.KEBAIKAN_DAN_PERLINDUNGAN -> Icons.Default.VerifiedUser
    DoaCategory.KAGUM -> Icons.Default.Visibility
    DoaCategory.ADAB_BERDOA -> Icons.AutoMirrored.Filled.FormatListBulleted
    DoaCategory.ISTIGFAR_TOBAT -> Icons.Default.Refresh
    DoaCategory.KEUTAMAAN_ZIKIR -> Icons.Default.AutoStories
    DoaCategory.BACAAN_ZIKIR -> Icons.Default.Spa
    DoaCategory.MAJELIS -> Icons.Default.Groups
    DoaCategory.MUSUH_PENGUASA -> Icons.Default.Gavel
    DoaCategory.ORANG_ZALIM_KAFIR -> Icons.Default.Block
    DoaCategory.HAJI_UMRAH -> Icons.Default.Public
    DoaCategory.SUJUD_TILAWAH -> Icons.Default.Bookmark
    DoaCategory.DALAM_SHALAT -> Icons.Default.AccessibilityNew
    DoaCategory.BACAAN_UCAPAN_SHALAT -> Icons.Default.RecordVoiceOver
    DoaCategory.IFTITAH -> Icons.Default.SelfImprovement
    DoaCategory.TAAWUZ -> Icons.Default.Shield
    DoaCategory.RUKUK -> Icons.Default.AccessibilityNew
    DoaCategory.IKTIDAL -> Icons.Default.AccessibilityNew
    DoaCategory.SUJUD -> Icons.Default.AccessibilityNew
    DoaCategory.DUDUK_ANTARA_DUA_SUJUD -> Icons.Default.SelfImprovement
    DoaCategory.TASYAHUD -> Icons.AutoMirrored.Filled.MenuBook
    DoaCategory.SHALAWAT_TASYAHUD -> Icons.Default.Star
    DoaCategory.SETELAH_TASYAHUD_AKHIR -> Icons.Default.AutoAwesome
    DoaCategory.SALAM_SHALAT -> Icons.Default.DoneAll
    DoaCategory.ZIKIR_SETELAH_SHALAT -> Icons.Default.Spa
}

private val TopicCardShape = RoundedCornerShape(14.dp)
private val TopicIconShape = RoundedCornerShape(12.dp)
private val DoaListItemShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDoaScreen(
    onBack: () -> Unit,
    onSelectDoa: (Doa) -> Unit = {},
    favoriteIds: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onCopyDoa: (Doa) -> Unit,
    onShareDoa: (Doa) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    var arabicFontSize by remember { mutableFloatStateOf(prefs.getArabicFontSize()) }
    var showLatin by remember { mutableStateOf(prefs.isShowLatin()) }
    val arabicFontStyle by remember(context) { PreferencesManager.observeArabicFontStyle(context) }.collectAsState()
    var detailDoa by remember { mutableStateOf<Doa?>(null) }

    var selectedTopic by remember { mutableStateOf<TopicItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTopic != null || isSearchActive) {
        if (isSearchActive) {
            isSearchActive = false
            searchQuery = ""
        } else if (selectedTopic != null) {
            selectedTopic = null
        }
    }

    val topics = remember {
        val countsByCategory = DoaRepository.doaList.groupingBy { it.category }.eachCount()
        DoaCategory.entries.mapNotNull { category ->
            val count = countsByCategory[category] ?: 0
            if (count == 0) null
            else TopicItem(
                title = category.title,
                description = "Koleksi lengkap $count doa & panduan",
                icon = iconForCategory(category),
                matchingCategory = category
            )
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    TopAppBar(
                        windowInsets = WindowInsets(0.dp),
                        title = {
                            Column {
                                Text(
                                    text = selectedTopic?.title ?: "Topik Kategori Doa",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (selectedTopic == null) "Pilih kategori dari ${topics.size} topik (${DoaRepository.doaList.size} doa)" else "Daftar Doa Pilihan",
                                    fontSize = 9.5.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                if (isSearchActive) {
                                    isSearchActive = false
                                    searchQuery = ""
                                } else if (selectedTopic != null) {
                                    selectedTopic = null
                                } else {
                                    onBack()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                isSearchActive = !isSearchActive
                                if (!isSearchActive) searchQuery = ""
                            }) {
                                Icon(
                                    imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = "Cari Doa",
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )

                    // Search Bar Input
                    AnimatedVisibility(
                        visible = isSearchActive,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = if (selectedTopic == null) "Cari doa atau topik..." else "Cari dalam daftar doa ini...",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val query = searchQuery.trim().lowercase()

        if (selectedTopic == null) {
            // Screen 1: List of Topics (or global search results if query is active)
            val filteredTopics = remember(query) {
                if (query.isBlank()) topics else topics.filter {
                    it.title.lowercase().contains(query) || it.description.lowercase().contains(query)
                }
            }

            val matchingDoas = remember(query) {
                if (query.isBlank()) emptyList() else DoaRepository.doaList.filter {
                    it.title.lowercase().contains(query) ||
                    it.latin.lowercase().contains(query) ||
                    it.translation.lowercase().contains(query)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (query.isNotBlank() && matchingDoas.isNotEmpty()) {
                    item {
                        Text(
                            text = "Ditemukan ${matchingDoas.size} Doa untuk \"$query\":",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    itemsIndexed(
                        items = matchingDoas,
                        key = { _, doa -> doa.id },
                        contentType = { _, _ -> "DoaListItem" }
                    ) { index, doa ->
                        TopicDoaListItem(
                            index = index,
                            doa = doa,
                            isFavorite = favoriteIds.contains(doa.id),
                            onToggleFavorite = { onToggleFavorite(doa.id) },
                            onClick = {
                                detailDoa = doa
                                onSelectDoa(doa)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Kategori Topik Terkait:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                items(
                    items = filteredTopics,
                    key = { it.title },
                    contentType = { "TopicItem" }
                ) { topic ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TopicCardShape)
                            .clickable {
                                selectedTopic = topic
                                searchQuery = ""
                                isSearchActive = false
                            },
                        shape = TopicCardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = TopicIconShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = topic.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = topic.description,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (filteredTopics.isEmpty() && matchingDoas.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(42.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Tidak ada topik atau doa yang cocok", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            // Screen 2: Menu list of prayers for the selected topic
            val topic = selectedTopic!!
            val topicDoas = remember(topic) {
                DoaRepository.doaList.filter { doa ->
                    when {
                        topic.matchingCategory != null -> doa.category == topic.matchingCategory
                        topic.keyword != null -> doa.title.contains(topic.keyword, ignoreCase = true) ||
                                doa.translation.contains(topic.keyword, ignoreCase = true) ||
                                doa.latin.contains(topic.keyword, ignoreCase = true)
                        else -> true
                    }
                }
            }

            val filteredDoas = remember(topicDoas, query) {
                if (query.isBlank()) topicDoas else topicDoas.filter {
                    it.title.lowercase().contains(query) ||
                    it.latin.lowercase().contains(query) ||
                    it.translation.lowercase().contains(query)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar ${filteredDoas.size} Doa: ${topic.title}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { selectedTopic = null },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Ganti Topik", fontSize = 11.5.sp)
                        }
                    }
                }

                if (filteredDoas.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(42.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Tidak ada doa yang cocok dengan pencarian", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredDoas,
                        key = { _, doa -> doa.id },
                        contentType = { _, _ -> "DoaListItem" }
                    ) { index, doa ->
                        TopicDoaListItem(
                            index = index,
                            doa = doa,
                            isFavorite = favoriteIds.contains(doa.id),
                            onToggleFavorite = { onToggleFavorite(doa.id) },
                            onClick = {
                                detailDoa = doa
                                onSelectDoa(doa)
                            }
                        )
                    }
                }
            }
        }
    }

    // Doa Detail Bottom Sheet directly inside TopicDoaScreen so it appears instantly
    detailDoa?.let { doa ->
        DoaDetailBottomSheet(
            doa = doa,
            isFavorite = favoriteIds.contains(doa.id),
            onFavoriteToggle = { onToggleFavorite(doa.id) },
            onDismiss = { detailDoa = null },
            onCopy = { onCopyDoa(doa) },
            onShare = { onShareDoa(doa) },
            arabicFontSize = arabicFontSize,
            onFontSizeChange = { newSize ->
                arabicFontSize = newSize
                prefs.setArabicFontSize(newSize)
            },
            showLatin = showLatin,
            onToggleLatin = { newShow ->
                showLatin = newShow
                prefs.setShowLatin(newShow)
            },
            arabicFontFamily = arabicFontStyle.fontFamily
        )
    }
}

/**
 * Clean & Compact Menu List Item for Topic Doa
 */
@Composable
private fun TopicDoaListItem(
    index: Int,
    doa: Doa,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DoaListItemShape)
            .clickable(onClick = onClick),
        shape = DoaListItemShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number badge (1, 2, 3...)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title and brief info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doa.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val subtitle = doa.source.ifBlank {
                    doa.translation.take(60)
                }
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

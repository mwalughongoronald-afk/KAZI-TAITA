package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.JobPostEntity
import com.example.data.model.WorkCategories
import com.example.ui.PostSubmitResult
import com.example.ui.components.JobListingCard
import com.example.ui.components.KaziSearchBar
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.PostWorkerOfferSheet
import com.example.ui.components.TownFilterRow
import com.example.ui.theme.BoltOrange
import com.example.ui.theme.BoltOrangeDark

@Composable
fun NatafutaKaziScreen(
    workers: List<JobPostEntity>,
    selectedTown: String?,
    selectedCategory: String?,
    searchQuery: String,
    isOnline: Boolean,
    onRefreshNetwork: () -> Unit,
    onTownSelected: (String?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenWorkerDetails: (Long) -> Unit,
    onSubmitWorkerOffer: suspend (String, String, String, String, String, String, Uri?) -> PostSubmitResult,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPostSheet by remember { mutableStateOf(false) }
    val categories = listOf<String?>(null) + WorkCategories.workerSkills
    val listState = rememberLazyListState()
    val topWorkerId = workers.firstOrNull()?.id

    LaunchedEffect(topWorkerId) {
        if (topWorkerId != null) {
            listState.scrollToItem(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Natafuta Kazi",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BoltOrangeDark
                    )
                    Text(
                        text = "Wafanyakazi wanaopatikana Taita Taveta",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NetworkStatusPill(
                    isOnline = isOnline,
                    onRefreshClick = onRefreshNetwork
                )
            }

            KaziSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Tafuta: Mama Fua, Shamba, Wundanyi...",
                testTag = "kazi_search_input"
            )

            Spacer(modifier = Modifier.height(8.dp))

            TownFilterRow(
                selectedTown = selectedTown,
                onTownSelected = onTownSelected
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected(category) },
                        label = { Text(category ?: "Kazi Zote") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BoltOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (workers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_state),
                        contentDescription = "Hakuna mfanyakazi bado",
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Hakuna mfanyakazi aliyeorodheshwa hapa",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Weka wasifu wako wa kazi ili wateja wakupigie simu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showPostSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BoltOrange),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Weka Wasifu Wako", color = Color.White)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(workers, key = { it.id }) { worker ->
                        JobListingCard(
                            post = worker,
                            onClick = { onOpenWorkerDetails(worker.id) }
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showPostSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_post_kazi"),
            containerColor = BoltOrange,
            contentColor = Color.White,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Weka Wasifu", style = MaterialTheme.typography.labelLarge) }
        )
    }

    if (showPostSheet) {
        PostWorkerOfferSheet(
            onDismiss = { showPostSheet = false },
            onSubmit = onSubmitWorkerOffer,
            onSuccessMessage = onShowMessage
        )
    }
}

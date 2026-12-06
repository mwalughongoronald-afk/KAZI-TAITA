package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.example.ui.PostSubmitResult
import com.example.ui.components.JobListingCard
import com.example.ui.components.KaziSearchBar
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.PostFundiRequestSheet
import com.example.ui.components.TownFilterRow
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MpesaGreenDark

@Composable
fun NatafutaFundiScreen(
    posts: List<JobPostEntity>,
    selectedTown: String?,
    searchQuery: String,
    isOnline: Boolean,
    onRefreshNetwork: () -> Unit,
    onTownSelected: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenPostDetails: (Long) -> Unit,
    onSubmitFundiRequest: suspend (String, String, String, String, String, String) -> PostSubmitResult,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPostSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val topPostId = posts.firstOrNull()?.id

    LaunchedEffect(topPostId) {
        if (topPostId != null) {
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
                        text = "Natafuta Fundi",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MpesaGreenDark
                    )
                    Text(
                        text = "Kazi zilizotumwa na wateja Taita Taveta",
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
                placeholder = "Tafuta kazi mfano: Fundi Maji, Voi...",
                testTag = "fundi_search_input"
            )

            Spacer(modifier = Modifier.height(10.dp))

            TownFilterRow(
                selectedTown = selectedTown,
                onTownSelected = onTownSelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (posts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_state),
                        contentDescription = "Hakuna kazi kwa sasa",
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Hakuna kazi katika mtaa huu bado",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bonyeza kitufe hapo chini kupost kazi ya kutafuta fundi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showPostSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Post Kazi Sasa", color = Color.White)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(posts, key = { it.id }) { post ->
                        JobListingCard(
                            post = post,
                            onClick = { onOpenPostDetails(post.id) }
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
                .testTag("fab_post_fundi"),
            containerColor = MpesaGreen,
            contentColor = Color.White,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Post Kazi", style = MaterialTheme.typography.labelLarge) }
        )
    }

    if (showPostSheet) {
        PostFundiRequestSheet(
            onDismiss = { showPostSheet = false },
            onSubmit = onSubmitFundiRequest,
            onSuccessMessage = onShowMessage
        )
    }
}

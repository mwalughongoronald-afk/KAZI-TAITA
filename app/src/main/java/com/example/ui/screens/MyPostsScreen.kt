package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.JobPostEntity
import com.example.ui.components.JobListingCard
import com.example.ui.theme.BoltOrange
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MpesaGreenDark
import com.example.ui.theme.TakenRed

@Composable
fun MyPostsScreen(
    myPosts: List<JobPostEntity>,
    onOpenDetails: (Long) -> Unit,
    onDeletePost: (Long) -> Unit,
    onToggleTaken: (Long, Boolean) -> Unit,
    onGoToFundi: () -> Unit,
    onGoToKazi: () -> Unit,
    modifier: Modifier = Modifier
) {
    var postToDelete by remember { mutableStateOf<JobPostEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Matangazo Yangu",
                style = MaterialTheme.typography.headlineMedium,
                color = MpesaGreenDark
            )
            Text(
                text = "Dhibiti kazi na wasifu uliochapisha (${myPosts.size})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (myPosts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_state),
                    contentDescription = "Hujatuma tangazo bado",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Hujachapisha tangazo lolote bado",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tuma tangazo la kutafuta fundi au weka wasifu wako wa kutafuta kazi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onGoToFundi,
                        colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("empty_my_posts_fundi_btn")
                    ) {
                        Text("Natafuta Fundi", color = Color.White)
                    }
                    Button(
                        onClick = onGoToKazi,
                        colors = ButtonDefaults.buttonColors(containerColor = BoltOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("empty_my_posts_kazi_btn")
                    ) {
                        Text("Natafuta Kazi", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(myPosts, key = { it.id }) { post ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JobListingCard(
                                post = post,
                                onClick = { onOpenDetails(post.id) }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onToggleTaken(post.id, !post.isTaken) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("my_post_taken_${post.id}"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (post.isTaken) MpesaGreen else BoltOrange
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(if (post.isTaken) "Fungua Tena" else "IMESHACHUKULIWA")
                                }

                                OutlinedButton(
                                    onClick = { postToDelete = post },
                                    modifier = Modifier.testTag("my_post_delete_${post.id}"),
                                    border = BorderStroke(1.dp, TakenRed),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Futa tangazo",
                                        tint = TakenRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Futa", color = TakenRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    postToDelete?.let { post ->
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            title = { Text("Futa Tangazo?") },
            text = { Text("Una uhakika unataka kufuta \"${post.jobTitle}\" (${post.town})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePost(post.id)
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TakenRed),
                    modifier = Modifier.testTag("confirm_delete_my_post")
                ) {
                    Text("Futa", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) {
                    Text("Ghairi")
                }
            }
        )
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.JobPostEntity
import com.example.data.model.PostType
import com.example.data.model.TaitaTown
import com.example.ui.theme.BoltOrange
import com.example.ui.theme.BoltOrangeContainer
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MpesaGreenContainer
import com.example.ui.theme.MpesaGreenDark
import com.example.ui.theme.OnBoltOrangeContainer
import com.example.ui.theme.OnMpesaGreenContainer
import com.example.ui.theme.TakenGreyBg
import com.example.ui.theme.TakenGreyBorder
import com.example.ui.theme.TakenGreyChipBg
import com.example.ui.theme.TakenGreyText
import com.example.util.ContactActions
import java.io.File

@Composable
fun NetworkStatusPill(
    isOnline: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable { onRefreshClick() }
            .testTag("network_status_pill"),
        color = if (isOnline) MpesaGreenContainer else BoltOrangeContainer,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            width = 1.dp,
            color = if (isOnline) MpesaGreen.copy(alpha = 0.5f) else BoltOrange.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) MpesaGreen else BoltOrange)
            )
            Icon(
                imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                contentDescription = if (isOnline) "Online" else "Offline",
                tint = if (isOnline) MpesaGreenDark else OnBoltOrangeContainer,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isOnline) "Online" else "Offline",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isOnline) MpesaGreenDark else OnBoltOrangeContainer
            )
        }
    }
}

@Composable
fun TownFilterRow(
    selectedTown: String?,
    onTownSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val towns = listOf<String?>(null) + TaitaTown.allNames

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(towns) { town ->
            val selected = selectedTown == town
            val label = town ?: "Miji Yote"
            FilterChip(
                selected = selected,
                onClick = { onTownSelected(town) },
                modifier = Modifier.testTag("town_chip_${town?.lowercase() ?: "all"}"),
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                leadingIcon = if (town != null) {
                    {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MpesaGreen,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

@Composable
fun KaziSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Tafuta",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun JobListingCard(
    post: JobPostEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFundiRequest = PostType.fromValue(post.postType) == PostType.FUNDI_REQUEST
    val isTaken = post.isTaken
    val accentColor = when {
        isTaken -> TakenGreyText
        isFundiRequest -> MpesaGreen
        else -> BoltOrange
    }
    val badgeBg = when {
        isTaken -> TakenGreyChipBg
        isFundiRequest -> MpesaGreenContainer
        else -> BoltOrangeContainer
    }
    val badgeText = when {
        isTaken -> TakenGreyText
        isFundiRequest -> OnMpesaGreenContainer
        else -> OnBoltOrangeContainer
    }
    val displayedPhone = if (post.isPhoneUnlocked) {
        post.phoneNumber
    } else {
        ContactActions.maskPhoneNumber(post.phoneNumber)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("job_card_${post.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTaken) TakenGreyBg else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isTaken) 0.dp else 2.dp),
        border = BorderStroke(
            1.dp,
            if (isTaken) TakenGreyBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isFundiRequest) "NATAFUTA FUNDI" else "NATAFUTA KAZI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = if (isTaken) TakenGreyChipBg else MpesaGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isTaken) "IMESHACHUKULIWA" else "INAPATIKANA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isTaken) TakenGreyText else OnMpesaGreenContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = ContactActions.formatRelativeTime(post.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!post.photoPath.isNullOrBlank() && File(post.photoPath).exists()) {
                    AsyncImage(
                        model = File(post.photoPath),
                        contentDescription = "Picha ya ${post.posterName}",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFundiRequest) Icons.Filled.Build else Icons.Filled.Person,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.jobTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = post.posterName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = ContactActions.formatKsh(post.priceKsh),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = if (isTaken) TakenGreyText else MpesaGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = post.town,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = post.description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (post.isPhoneUnlocked && !isTaken) Icons.Filled.Phone else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = when {
                            isTaken -> TakenGreyText
                            post.isPhoneUnlocked -> MpesaGreenDark
                            else -> BoltOrange
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = displayedPhone,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isTaken -> TakenGreyText
                            post.isPhoneUnlocked -> MpesaGreenDark
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Surface(
                    color = when {
                        isTaken -> TakenGreyChipBg
                        post.isPhoneUnlocked -> MpesaGreenContainer
                        else -> BoltOrangeContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (post.isPhoneUnlocked && !isTaken) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MpesaGreenDark,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = when {
                                isTaken -> "IMESHACHUKULIWA"
                                post.isPhoneUnlocked -> "Namba Imefunguliwa"
                                else -> "Lipa KSH 50 Kuona Namba"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isTaken -> TakenGreyText
                                post.isPhoneUnlocked -> OnMpesaGreenContainer
                                else -> OnBoltOrangeContainer
                            }
                        )
                    }
                }
            }
        }
    }
}

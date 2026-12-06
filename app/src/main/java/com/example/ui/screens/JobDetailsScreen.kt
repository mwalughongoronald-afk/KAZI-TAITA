package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.JobPostEntity
import com.example.data.local.PaymentRequestEntity
import com.example.data.model.PostType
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
import com.example.ui.theme.TakenRed
import com.example.ui.theme.TakenRedContainer
import com.example.util.ContactActions
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailsScreen(
    post: JobPostEntity?,
    latestPayment: PaymentRequestEntity?,
    onBack: () -> Unit,
    onOpenPaymentScreen: (Long) -> Unit,
    onToggleTaken: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Maelezo ya Kazi", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Rudi Nyuma"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (post == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Kazi haikupatikana au imefutwa.")
            }
            return@Scaffold
        }

        val isFundiRequest = PostType.fromValue(post.postType) == PostType.FUNDI_REQUEST
        val isTaken = post.isTaken
        val accentColor = when {
            isTaken -> TakenGreyText
            isFundiRequest -> MpesaGreen
            else -> BoltOrange
        }
        val isPending = !isTaken && !post.isPhoneUnlocked &&
            latestPayment?.status == PaymentRequestEntity.STATUS_PENDING
        val isRejected = !isTaken && !post.isPhoneUnlocked &&
            latestPayment?.status == PaymentRequestEntity.STATUS_REJECTED

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isTaken) {
                Surface(
                    color = TakenGreyBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, TakenGreyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_taken_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = TakenGreyText)
                        Column {
                            Text(
                                text = "IMESHACHUKULIWA",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TakenGreyText
                            )
                            Text(
                                text = "Kazi hii tayari imeshachukuliwa. Huwezi kulipia KSH 50 wala kuomba namba tena.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TakenGreyText
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isTaken) TakenGreyBg else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isTaken) 0.dp else 2.dp),
                border = if (isTaken) BorderStroke(1.dp, TakenGreyBorder) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!post.photoPath.isNullOrBlank() && File(post.photoPath).exists()) {
                            AsyncImage(
                                model = File(post.photoPath),
                                contentDescription = "Picha ya ${post.posterName}",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFundiRequest) Icons.Filled.Build else Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = when {
                                        isTaken -> TakenGreyChipBg
                                        isFundiRequest -> MpesaGreenContainer
                                        else -> BoltOrangeContainer
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isFundiRequest) "NATAFUTA FUNDI" else "NATAFUTA KAZI",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isTaken -> TakenGreyText
                                            isFundiRequest -> OnMpesaGreenContainer
                                            else -> OnBoltOrangeContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                Surface(
                                    color = if (isTaken) TakenGreyChipBg else MpesaGreenContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("details_status_badge")
                                ) {
                                    Text(
                                        text = if (isTaken) "IMESHACHUKULIWA" else "INAPATIKANA",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isTaken) TakenGreyText else OnMpesaGreenContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = post.jobTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${post.posterName} • ${ContactActions.formatRelativeTime(post.createdAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (isTaken) TakenGreyChipBg else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Bei ya Kazi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ContactActions.formatKsh(post.priceKsh),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accentColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Surface(
                            color = if (isTaken) TakenGreyChipBg else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Mtaa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = if (isTaken) TakenGreyText else MpesaGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = post.town,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Maelezo ya Kazi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (post.isMine) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_taken_control")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Tangazo Lako (Mwenye Kazi)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { onToggleTaken(post.id, !isTaken) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("owner_mark_taken_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTaken) MpesaGreen else TakenGreyText
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (isTaken) "FUNGUA TENA (INAPATIKANA)" else "IMESHACHUKULIWA",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Phone Unlock Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isTaken && !post.isPhoneUnlocked) TakenGreyBg else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.5.dp,
                    when {
                        isTaken && !post.isPhoneUnlocked -> TakenGreyBorder
                        post.isPhoneUnlocked -> MpesaGreen
                        else -> BoltOrange.copy(alpha = 0.65f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isTaken && !post.isPhoneUnlocked -> TakenGreyChipBg
                                        post.isPhoneUnlocked -> MpesaGreenContainer
                                        else -> BoltOrangeContainer
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (post.isPhoneUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = when {
                                    isTaken && !post.isPhoneUnlocked -> TakenGreyText
                                    post.isPhoneUnlocked -> MpesaGreenDark
                                    else -> OnBoltOrangeContainer
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (post.isPhoneUnlocked) {
                                    post.phoneNumber
                                } else {
                                    ContactActions.maskPhoneNumber(post.phoneNumber)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isTaken && !post.isPhoneUnlocked) TakenGreyText else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("details_phone_display")
                            )
                            Text(
                                text = when {
                                    isTaken && !post.isPhoneUnlocked -> "Kazi hii imeshachukuliwa • Haiwezekani kuomba namba"
                                    post.isPhoneUnlocked -> "Admin amethibitisha malipo • Piga simu sasa"
                                    else -> "Namba imefichwa. Lipa KSH 50 na Admin athibitishe."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isTaken && !post.isPhoneUnlocked) TakenGreyText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isTaken && !post.isPhoneUnlocked) {
                        Surface(
                            color = TakenGreyChipBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_taken_blocked_notice")
                        ) {
                            Text(
                                text = "IMESHACHUKULIWA — Huwezi kulipia KSH 50 wala kuomba namba tena.",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = TakenGreyText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else if (isPending && latestPayment != null) {
                        Surface(
                            color = BoltOrangeContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("details_pending_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HourglassTop,
                                    contentDescription = null,
                                    tint = OnBoltOrangeContainer
                                )
                                Column {
                                    Text(
                                        text = "Imetumwa kwa Admin. Subiri dakika chache uthibitishe.",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OnBoltOrangeContainer
                                    )
                                    Text(
                                        text = "Code: ${latestPayment.mpesaCode} • Simu: ${latestPayment.payerPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnBoltOrangeContainer
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { onOpenPaymentScreen(post.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ona_namba_button"),
                            border = BorderStroke(1.dp, BoltOrange),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Angalia Hali ya Malipo", color = OnBoltOrangeContainer)
                        }
                    } else if (!post.isPhoneUnlocked) {
                        if (isRejected) {
                            Surface(
                                color = TakenRedContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("details_rejected_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = TakenRed)
                                    Text(
                                        text = "Code haikupatikana, jaribu tena au wasiliana na Admin.",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TakenRed
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onOpenPaymentScreen(post.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("ona_namba_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "LIPA KSH 50 KUONA NAMBA",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    } else {
                        Button(
                            onClick = { ContactActions.openDialer(context, post.phoneNumber) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("call_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MpesaGreenDark,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Piga Simu")
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("PIGA SIMU", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

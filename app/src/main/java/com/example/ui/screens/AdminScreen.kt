package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

private enum class PaymentFilter(val label: String) {
    PENDING("Zinazosubiri"),
    ALL("Zote"),
    APPROVED("Zilizokubaliwa"),
    REJECTED("Zilizokataliwa")
}

private enum class AdminPostFilter(val label: String) {
    ALL("Zote"),
    FUNDI("Natafuta Fundi"),
    KAZI("Natafuta Kazi"),
    TAKEN("Zilizochukuliwa")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    allPosts: List<JobPostEntity>,
    paymentRequests: List<PaymentRequestEntity>,
    todayRevenueKsh: Int,
    onBack: () -> Unit,
    onOpenDetails: (Long) -> Unit,
    onApprovePayment: (PaymentRequestEntity) -> Unit,
    onRejectPayment: (Long) -> Unit,
    onToggleTaken: (Long, Boolean) -> Unit,
    onDeletePost: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var paymentFilter by remember { mutableStateOf(PaymentFilter.PENDING) }
    var postFilter by remember { mutableStateOf(AdminPostFilter.ALL) }
    var postToDelete by remember { mutableStateOf<JobPostEntity?>(null) }

    val pendingCount = paymentRequests.count { it.status == PaymentRequestEntity.STATUS_PENDING }
    val totalKazi = allPosts.size
    val takenCount = allPosts.count { it.isTaken }

    val filteredPayments = remember(paymentRequests, paymentFilter) {
        when (paymentFilter) {
            PaymentFilter.PENDING -> paymentRequests.filter { it.status == PaymentRequestEntity.STATUS_PENDING }
            PaymentFilter.ALL -> paymentRequests
            PaymentFilter.APPROVED -> paymentRequests.filter { it.status == PaymentRequestEntity.STATUS_APPROVED }
            PaymentFilter.REJECTED -> paymentRequests.filter { it.status == PaymentRequestEntity.STATUS_REJECTED }
        }
    }

    val filteredPosts = remember(allPosts, postFilter) {
        when (postFilter) {
            AdminPostFilter.ALL -> allPosts
            AdminPostFilter.FUNDI -> allPosts.filter { it.postType == PostType.FUNDI_REQUEST.value }
            AdminPostFilter.KAZI -> allPosts.filter { it.postType == PostType.WORKER_OFFER.value }
            AdminPostFilter.TAKEN -> allPosts.filter { it.isTaken }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin — Thibitisha Malipo", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "KUBALI au KATAA code za M-Pesa (KSH 50)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MpesaGreenDark,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MpesaGreen
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("admin_tab_payments"),
                    text = { Text("Malipo ($pendingCount)") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("admin_tab_posts"),
                    text = { Text("Matangazo ($totalKazi)") }
                )
            }

            if (selectedTab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PaymentFilter.entries) { filter ->
                        FilterChip(
                            selected = paymentFilter == filter,
                            onClick = { paymentFilter = filter },
                            modifier = Modifier.testTag("payment_filter_${filter.name.lowercase()}"),
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MpesaGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (filteredPayments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = BoltOrange,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Hakuna maombi ya malipo hapa",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Watu wakituma Code ya M-Pesa ya KSH 50 utaziona hapa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredPayments, key = { it.id }) { req ->
                            val statusBg = when (req.status) {
                                PaymentRequestEntity.STATUS_APPROVED -> MpesaGreenContainer
                                PaymentRequestEntity.STATUS_REJECTED -> TakenRedContainer
                                else -> BoltOrangeContainer
                            }
                            val statusFg = when (req.status) {
                                PaymentRequestEntity.STATUS_APPROVED -> OnMpesaGreenContainer
                                PaymentRequestEntity.STATUS_REJECTED -> TakenRed
                                else -> OnBoltOrangeContainer
                            }
                            val statusLabel = when (req.status) {
                                PaymentRequestEntity.STATUS_APPROVED -> "IMEKUBALIWA"
                                PaymentRequestEntity.STATUS_REJECTED -> "IMEKATALIWA"
                                else -> "INASUBIRI"
                            }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_payment_card_${req.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = req.payerName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                text = statusLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = statusFg,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "Code ya M-Pesa: ${req.mpesaCode}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MpesaGreenDark
                                            )
                                            Text(
                                                text = "Namba ya Mlipaji: ${req.payerPhone}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = "Kazi: ${req.postTitle} (${req.postTown}) • ${req.posterName}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = "Saa: ${ContactActions.formatPaymentTimestamp(req.createdAtMillis)} • KSH ${req.amountKsh}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (req.status == PaymentRequestEntity.STATUS_PENDING) {
                                        val targetPostTaken = allPosts.firstOrNull { it.id == req.postId }?.isTaken == true
                                        if (targetPostTaken) {
                                            Text(
                                                text = "Kazi hii tayari IMESHACHUKULIWA (haiwezi kufunguliwa tena).",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TakenGreyText
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    onApprovePayment(req)
                                                    onShowMessage("Imekubaliwa! Namba ya ${req.posterName} imefunguliwa.")
                                                },
                                                enabled = !targetPostTaken,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("admin_kubali_${req.id}"),
                                                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.size(6.dp))
                                                Text("KUBALI", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    onRejectPayment(req.id)
                                                    onShowMessage("Ombi limekataliwa.")
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("admin_kataa_${req.id}"),
                                                border = BorderStroke(1.5.dp, TakenRed),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = null, tint = TakenRed, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.size(6.dp))
                                                Text("KATAA", color = TakenRed, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportCard(
                            label = "Total Kazi",
                            value = "$totalKazi",
                            bg = MpesaGreenContainer,
                            fg = OnMpesaGreenContainer,
                            testTag = "report_total_kazi",
                            modifier = Modifier.weight(1f)
                        )
                        ReportCard(
                            label = "Zilizochukuliwa",
                            value = "$takenCount",
                            bg = TakenRedContainer,
                            fg = TakenRed,
                            testTag = "report_taken_kazi",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ReportCard(
                        label = "Pesa ya Leo (Yaliyokubaliwa)",
                        value = ContactActions.formatKsh(todayRevenueKsh),
                        bg = BoltOrangeContainer,
                        fg = OnBoltOrangeContainer,
                        testTag = "report_pesa_leo",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminPostFilter.entries) { filter ->
                        FilterChip(
                            selected = postFilter == filter,
                            onClick = { postFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MpesaGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (filteredPosts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Work,
                                contentDescription = null,
                                tint = MpesaGreen,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Hakuna kazi hapa kwa sasa",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredPosts, key = { it.id }) { post ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (post.isTaken) TakenGreyBg else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (post.isTaken) TakenGreyBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${post.posterName} • ${post.town}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (post.isTaken) TakenGreyText else MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = if (post.isTaken) TakenGreyChipBg else MpesaGreenContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (post.isTaken) "IMESHACHUKULIWA" else "INAPATIKANA",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (post.isTaken) TakenGreyText else OnMpesaGreenContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${post.jobTitle} • ${ContactActions.formatKsh(post.priceKsh)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BoltOrange
                                    )

                                    Text(
                                        text = post.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Phone,
                                            contentDescription = null,
                                            tint = MpesaGreenDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Simu: ${post.phoneNumber}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MpesaGreenDark
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onOpenDetails(post.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Angalia")
                                        }

                                        Button(
                                            onClick = {
                                                val nextState = !post.isTaken
                                                onToggleTaken(post.id, nextState)
                                                onShowMessage(
                                                    if (nextState) "Imewekwa IMESHACHUKULIWA" else "Imefunguliwa tena (INAPATIKANA)"
                                                )
                                            },
                                            modifier = Modifier.testTag("admin_toggle_taken_${post.id}"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (post.isTaken) MpesaGreenDark else TakenGreyText
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Text(
                                                text = if (post.isTaken) "Fungua" else "IMESHACHUKULIWA",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { postToDelete = post },
                                            modifier = Modifier.testTag("admin_delete_${post.id}"),
                                            border = BorderStroke(1.dp, TakenRed),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = "Futa kazi",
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
        }
    }

    postToDelete?.let { post ->
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            title = { Text("Futa Kazi Hii?") },
            text = { Text("Unataka kufuta kazi ya ${post.posterName} (${post.town})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePost(post.id)
                        onShowMessage("Kazi imefutwa na Admin.")
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TakenRed),
                    modifier = Modifier.testTag("admin_confirm_delete")
                ) {
                    Text("Futa Kabisa", color = Color.White)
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

@Composable
private fun ReportCard(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = fg
            )
        }
    }
}

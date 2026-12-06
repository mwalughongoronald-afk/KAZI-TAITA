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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.JobPostEntity
import com.example.data.local.PaymentRequestEntity
import com.example.ui.PostSubmitResult
import com.example.ui.components.NetworkStatusPill
import com.example.ui.theme.BoltOrange
import com.example.ui.theme.BoltOrangeContainer
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MpesaGreenContainer
import com.example.ui.theme.MpesaGreenDark
import com.example.ui.theme.OnBoltOrangeContainer
import com.example.ui.theme.OnMpesaGreenContainer
import com.example.ui.theme.TakenGreyBg
import com.example.ui.theme.TakenGreyBorder
import com.example.ui.theme.TakenGreyText
import com.example.ui.theme.TakenRed
import com.example.ui.theme.TakenRedContainer
import com.example.util.ContactActions
import kotlinx.coroutines.launch

private const val POCHI_NUMBER = "0742736119"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpesaPaymentScreen(
    post: JobPostEntity?,
    latestPayment: PaymentRequestEntity?,
    savedUserPhone: String,
    isOnline: Boolean,
    onRefreshNetwork: () -> Unit,
    onBack: () -> Unit,
    onSubmitPaymentCode: suspend (JobPostEntity, String, String) -> PostSubmitResult,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var payerPhone by rememberSaveable(post?.id) { mutableStateOf(savedUserPhone) }
    var mpesaCode by rememberSaveable(post?.id) { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lipa KSH 50", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("payment_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Rudi Nyuma"
                        )
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) {
                        NetworkStatusPill(
                            isOnline = isOnline,
                            onRefreshClick = onRefreshNetwork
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
                Text("Kazi haikupatikana.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (post.isPhoneUnlocked) {
                // Approved by Admin -> shows real phone + PIGA SIMU
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MpesaGreenContainer),
                    border = BorderStroke(1.5.dp, MpesaGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_unlocked_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MpesaGreenDark,
                                modifier = Modifier.size(32.dp)
                            )
                            Column {
                                Text(
                                    text = "Malipo Yamethibitishwa!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnMpesaGreenContainer
                                )
                                Text(
                                    text = "Admin amekubali malipo yako ya KSH 50",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MpesaGreenDark
                                )
                            }
                        }

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${post.posterName} • ${post.jobTitle} (${post.town})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = post.phoneNumber,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MpesaGreenDark,
                                    modifier = Modifier.testTag("approved_phone_number")
                                )
                            }
                        }

                        Button(
                            onClick = { ContactActions.openDialer(context, post.phoneNumber) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("payment_call_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreenDark),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Piga Simu", tint = Color.White)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("PIGA SIMU", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MpesaGreenDark),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Rudi Kwenye Kazi", color = MpesaGreenDark)
                        }
                    }
                }
            } else if (post.isTaken) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = TakenGreyBg),
                    border = BorderStroke(1.5.dp, TakenGreyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_taken_blocked_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "IMESHACHUKULIWA",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = TakenGreyText
                        )
                        Text(
                            text = "Kazi hii tayari IMESHACHUKULIWA. Huwezi kulipia KSH 50 wala kuomba namba ya kazi hii tena.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TakenGreyText
                        )
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, TakenGreyText),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Rudi Nyuma", color = TakenGreyText)
                        }
                    }
                }
            } else if (latestPayment != null && latestPayment.status == PaymentRequestEntity.STATUS_PENDING) {
                // Pending Admin confirmation -> phone remains hidden
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BoltOrangeContainer),
                    border = BorderStroke(1.5.dp, BoltOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_pending_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = null,
                                tint = OnBoltOrangeContainer,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Inasubiri Uthibitisho wa Admin",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnBoltOrangeContainer
                            )
                        }

                        Text(
                            text = "Imetumwa kwa Admin. Subiri dakika chache uthibitishe.",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OnBoltOrangeContainer
                        )

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Code ya M-Pesa: ${latestPayment.mpesaCode}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Namba uliyolipa nayo: ${latestPayment.payerPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Namba imefichwa: ${ContactActions.maskPhoneNumber(post.phoneNumber)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BoltOrange
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, OnBoltOrangeContainer),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Rudi Nyuma", color = OnBoltOrangeContainer)
                        }
                    }
                }
            } else {
                // Header Pochi la Biashara Card: 0742736119 • KSH 50
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(MpesaGreen, MpesaGreenDark)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Payments,
                                        contentDescription = "M-Pesa",
                                        tint = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Lipa KSH 50 • Pochi la Biashara",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${post.jobTitle} • ${post.town} • ${post.posterName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Pochi la Biashara: $POCHI_NUMBER • KSH 50",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "1. Piga *334#\n2. Chagua Pochi la Biashara\n3. Chagua 2. Lipa na Pochi\n4. Weka $POCHI_NUMBER\n5. Weka 50\n6. Paste hapa code ya M-PESA uliyotumiwa",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White.copy(alpha = 0.96f)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(POCHI_NUMBER))
                                            onShowMessage("Namba $POCHI_NUMBER imenakiliwa!")
                                        },
                                        modifier = Modifier.testTag("copy_send_money_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Nakili Namba",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (latestPayment != null && latestPayment.status == PaymentRequestEntity.STATUS_REJECTED) {
                    Surface(
                        color = TakenRedContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TakenRed.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_rejected_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = TakenRed)
                            Text(
                                text = "Code haikupatikana, jaribu tena au wasiliana na Admin.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TakenRed
                            )
                        }
                    }
                }

                if (!isOnline) {
                    Surface(
                        color = BoltOrangeContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BoltOrange.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_offline_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.WifiOff, contentDescription = null, tint = OnBoltOrangeContainer)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Malipo yanahitaji mtandao (Data/Wi-Fi)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnBoltOrangeContainer
                                )
                                Text(
                                    text = "Kazi zote zinafanya kazi Offline, ila kutuma code ya M-PESA kunahitaji mtandao.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBoltOrangeContainer
                                )
                            }
                        }
                    }
                }

                // Paste Code Form
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, BoltOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Paste hapa code ya M-PESA uliyotumiwa baada ya kulipa KSH 50 kwa Pochi ($POCHI_NUMBER) ili Admin athibitishe:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = payerPhone,
                            onValueChange = {
                                payerPhone = it
                                errorMessage = null
                            },
                            label = { Text("Namba yako uliyotumia kulipa") },
                            placeholder = { Text("Mfano: 0712345678") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payer_phone_input")
                        )

                        OutlinedTextField(
                            value = mpesaCode,
                            onValueChange = { input ->
                                mpesaCode = input.uppercase().filter { it.isLetterOrDigit() }.take(16)
                                errorMessage = null
                            },
                            label = { Text("Code ya M-Pesa") },
                            placeholder = { Text("Mfano: QK7X123ABC") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mpesa_code_input")
                        )

                        errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TakenRed,
                                modifier = Modifier.testTag("payment_error_text")
                            )
                        }

                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                isSubmitting = true
                                scope.launch {
                                    when (val res = onSubmitPaymentCode(post, mpesaCode, payerPhone)) {
                                        is PostSubmitResult.Success -> {
                                            isSubmitting = false
                                            mpesaCode = ""
                                            onShowMessage(res.message)
                                        }
                                        is PostSubmitResult.Error -> {
                                            isSubmitting = false
                                            errorMessage = res.message
                                        }
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("submit_mpesa_code_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (isSubmitting) "Inatuma..." else "TUMA KWA UHAKIKI",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

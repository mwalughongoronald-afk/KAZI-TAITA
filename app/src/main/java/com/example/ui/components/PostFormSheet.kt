package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PostType
import com.example.data.model.TaitaTown
import com.example.data.model.WorkCategories
import com.example.ui.PostSubmitResult
import com.example.ui.theme.BoltOrange
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.TakenRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostKaziBureSheet(
    onDismiss: () -> Unit,
    onSubmit: suspend (
        name: String,
        postType: PostType,
        town: String,
        phone: String,
        priceText: String,
        description: String
    ) -> PostSubmitResult,
    onSuccessMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(PostType.FUNDI_REQUEST) }
    var selectedTown by remember { mutableStateOf(TaitaTown.VOI.displayName) }
    var phone by remember { mutableStateOf("") }
    var priceKsh by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "POST KAZI YAKO - BURE",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MpesaGreen
                    )
                    Text(
                        text = "Inaonekana mara moja kwenye Home Screen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Funga")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Jina lako") },
                placeholder = { Text("Mfano: Mwamburi Juma") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_name_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Unatafuta nini?",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedType == PostType.FUNDI_REQUEST,
                    onClick = { selectedType = PostType.FUNDI_REQUEST; errorMsg = null },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("type_fundi_chip"),
                    label = { Text("Natafuta Fundi") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MpesaGreen,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedType == PostType.WORKER_OFFER,
                    onClick = { selectedType = PostType.WORKER_OFFER; errorMsg = null },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("type_kazi_chip"),
                    label = { Text("Natafuta Kazi") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BoltOrange,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Text(
                text = "Mtaa",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TaitaTown.allNames.forEach { town ->
                    FilterChip(
                        selected = selectedTown == town,
                        onClick = { selectedTown = town },
                        modifier = Modifier.testTag("post_town_${town.lowercase()}"),
                        label = { Text(town) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MpesaGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMsg = null },
                label = { Text("Namba yako ya simu") },
                placeholder = { Text("Mfano: 0712345678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_phone_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = priceKsh,
                onValueChange = { priceKsh = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = { Text("Bei ya kazi (KSH)") },
                placeholder = { Text("Mfano: 1500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_price_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; errorMsg = null },
                label = { Text("Maelezo ya kazi") },
                placeholder = { Text("Mfano: Natafuta fundi wa maji Voi, bomba linavuja...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_desc_input"),
                shape = RoundedCornerShape(14.dp)
            )

            errorMsg?.let { err ->
                Text(
                    text = err,
                    color = TakenRed,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("post_error_text")
                )
            }

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        when (
                            val res = onSubmit(
                                name,
                                selectedType,
                                selectedTown,
                                phone,
                                priceKsh,
                                description
                            )
                        ) {
                            is PostSubmitResult.Success -> {
                                isSaving = false
                                onSuccessMessage(res.message)
                                onDismiss()
                            }
                            is PostSubmitResult.Error -> {
                                isSaving = false
                                errorMsg = res.message
                            }
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_post_kazi_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isSaving) "Inahifadhi..." else "POST KAZI",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostFundiRequestSheet(
    onDismiss: () -> Unit,
    onSubmit: suspend (
        name: String,
        jobTitle: String,
        town: String,
        priceText: String,
        phone: String,
        description: String
    ) -> PostSubmitResult,
    onSuccessMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var selectedTown by remember { mutableStateOf(TaitaTown.VOI.displayName) }
    var priceKsh by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Natafuta Fundi",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MpesaGreen
                    )
                    Text(
                        text = "Tangaza kazi unayohitaji mfanyakazi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Funga")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Jina lako") },
                placeholder = { Text("Mfano: Mwamburi Juma") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fundi_name_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Kazi gani?",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkCategories.fundiQuickJobs.forEach { job ->
                    FilterChip(
                        selected = jobTitle.equals(job, ignoreCase = true),
                        onClick = { jobTitle = job; errorMsg = null },
                        label = { Text(job) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MpesaGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = jobTitle,
                onValueChange = { jobTitle = it; errorMsg = null },
                label = { Text("Kazi unayohitaji") },
                placeholder = { Text("Mfano: Fundi wa maji") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fundi_job_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Mtaa",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TaitaTown.allNames.forEach { town ->
                    FilterChip(
                        selected = selectedTown == town,
                        onClick = { selectedTown = town },
                        label = { Text(town) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MpesaGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = priceKsh,
                onValueChange = { priceKsh = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = { Text("Bei ya kazi (KSH)") },
                placeholder = { Text("Mfano: 1500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fundi_price_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMsg = null },
                label = { Text("Namba yako ya simu") },
                placeholder = { Text("Mfano: 0712345678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fundi_phone_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; errorMsg = null },
                label = { Text("Maelezo ya kazi") },
                placeholder = { Text("Mfano: Natafuta fundi wa maji Voi, 1500...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("fundi_desc_input"),
                shape = RoundedCornerShape(14.dp)
            )

            errorMsg?.let { err ->
                Text(
                    text = err,
                    color = TakenRed,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        when (val res = onSubmit(name, jobTitle, selectedTown, priceKsh, phone, description)) {
                            is PostSubmitResult.Success -> {
                                isSaving = false
                                onSuccessMessage(res.message)
                                onDismiss()
                            }
                            is PostSubmitResult.Error -> {
                                isSaving = false
                                errorMsg = res.message
                            }
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_fundi_post_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isSaving) "Inahifadhi..." else "POST KAZI",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostWorkerOfferSheet(
    onDismiss: () -> Unit,
    onSubmit: suspend (
        name: String,
        skill: String,
        town: String,
        pricePerDayText: String,
        phone: String,
        description: String,
        photoUri: Uri?
    ) -> PostSubmitResult,
    onSuccessMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf(WorkCategories.workerSkills.first()) }
    var selectedTown by remember { mutableStateOf(TaitaTown.WUNDANYI.displayName) }
    var pricePerDay by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) selectedPhotoUri = uri }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Natafuta Kazi",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BoltOrange
                    )
                    Text(
                        text = "Weka wasifu wako wateja wakupate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Funga")
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("pick_worker_photo_button"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, BoltOrange.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedPhotoUri != null) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Picha uliyochagua",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BoltOrange.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Chagua picha",
                                tint = BoltOrange
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedPhotoUri != null) "Picha Imechaguliwa" else "Weka Picha Yako (Hiari)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Bonyeza hapa kuchagua picha kutoka simu yako",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedPhotoUri != null) {
                        OutlinedButton(onClick = { selectedPhotoUri = null }) {
                            Text("Ondoa")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Jina lako") },
                placeholder = { Text("Mfano: Beatrice Mwakio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("worker_name_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Kazi Unayoweza Kufanya",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkCategories.workerSkills.forEach { skill ->
                    FilterChip(
                        selected = selectedSkill == skill,
                        onClick = { selectedSkill = skill; errorMsg = null },
                        label = { Text(skill) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BoltOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text(
                text = "Mtaa",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TaitaTown.allNames.forEach { town ->
                    FilterChip(
                        selected = selectedTown == town,
                        onClick = { selectedTown = town },
                        label = { Text(town) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MpesaGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = pricePerDay,
                onValueChange = { pricePerDay = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = { Text("Bei ya kazi kwa siku (KSH)") },
                placeholder = { Text("Mfano: 800") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("worker_price_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMsg = null },
                label = { Text("Namba yako ya simu") },
                placeholder = { Text("Mfano: 0723914502") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("worker_phone_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; errorMsg = null },
                label = { Text("Maelezo ya kazi (Hiari)") },
                placeholder = { Text("Mfano: Mimi ni mama fua Wundanyi, 800 kwa siku") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("worker_desc_input"),
                shape = RoundedCornerShape(14.dp)
            )

            errorMsg?.let { err ->
                Text(
                    text = err,
                    color = TakenRed,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        when (
                            val res = onSubmit(
                                name,
                                selectedSkill,
                                selectedTown,
                                pricePerDay,
                                phone,
                                description,
                                selectedPhotoUri
                            )
                        ) {
                            is PostSubmitResult.Success -> {
                                isSaving = false
                                onSuccessMessage(res.message)
                                onDismiss()
                            }
                            is PostSubmitResult.Error -> {
                                isSaving = false
                                errorMsg = res.message
                            }
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_worker_post_button"),
                colors = ButtonDefaults.buttonColors(containerColor = BoltOrange),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isSaving) "Inahifadhi..." else "POST KAZI",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.JobPostEntity
import com.example.data.local.PaymentRequestEntity
import com.example.data.model.PostType
import com.example.data.repository.KaziRepository
import com.example.util.NetworkMonitor
import com.example.util.PhotoStorageHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

sealed class PostSubmitResult {
    data class Success(val postId: Long, val message: String) : PostSubmitResult()
    data class Error(val message: String) : PostSubmitResult()
}

class KaziTaitaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("kazi_taita_prefs", Context.MODE_PRIVATE)
    private val repository: KaziRepository
    private val networkMonitor = NetworkMonitor(application)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _savedUserPhone = MutableStateFlow(prefs.getString("user_phone", "") ?: "")
    val savedUserPhone: StateFlow<String> = _savedUserPhone.asStateFlow()

    private val _selectedTown = MutableStateFlow<String?>(null)
    val selectedTown: StateFlow<String?> = _selectedTown.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _fundiSearchQuery = MutableStateFlow("")
    val fundiSearchQuery: StateFlow<String> = _fundiSearchQuery.asStateFlow()

    private val _kaziSearchQuery = MutableStateFlow("")
    val kaziSearchQuery: StateFlow<String> = _kaziSearchQuery.asStateFlow()

    private val _selectedWorkerCategory = MutableStateFlow<String?>(null)
    val selectedWorkerCategory: StateFlow<String?> = _selectedWorkerCategory.asStateFlow()

    val allPosts: StateFlow<List<JobPostEntity>>
    val homePosts: StateFlow<List<JobPostEntity>>
    val allPaymentRequests: StateFlow<List<PaymentRequestEntity>>
    val pendingPaymentsCount: StateFlow<Int>
    val todayRevenueKsh: StateFlow<Int>

    val fundiRequests: StateFlow<List<JobPostEntity>>
    val workerOffers: StateFlow<List<JobPostEntity>>
    val myPosts: StateFlow<List<JobPostEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = KaziRepository(db.jobPostDao(), db.paymentRequestDao())

        viewModelScope.launch {
            repository.ensureSeedData()
        }

        allPosts = repository.allPosts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

        homePosts = combine(allPosts, _selectedTown, _homeSearchQuery) { posts, town, query ->
            posts.filter { post ->
                (town == null || post.town.equals(town, ignoreCase = true)) &&
                    (query.isBlank() ||
                        post.posterName.contains(query, ignoreCase = true) ||
                        post.jobTitle.contains(query, ignoreCase = true) ||
                        post.description.contains(query, ignoreCase = true) ||
                        post.town.contains(query, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

        allPaymentRequests = repository.allPaymentRequests.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

        pendingPaymentsCount = allPaymentRequests
            .map { list -> list.count { it.status == PaymentRequestEntity.STATUS_PENDING } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

        todayRevenueKsh = allPaymentRequests
            .map { requests ->
                val startOfDay = getStartOfDayMillis()
                requests
                    .filter {
                        it.status == PaymentRequestEntity.STATUS_APPROVED &&
                            it.createdAtMillis >= startOfDay
                    }
                    .sumOf { it.amountKsh }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

        fundiRequests = combine(allPosts, _selectedTown, _fundiSearchQuery) { posts, town, query ->
            posts.filter { post ->
                post.postType == PostType.FUNDI_REQUEST.value &&
                    (town == null || post.town.equals(town, ignoreCase = true)) &&
                    (query.isBlank() ||
                        post.jobTitle.contains(query, ignoreCase = true) ||
                        post.description.contains(query, ignoreCase = true) ||
                        post.posterName.contains(query, ignoreCase = true) ||
                        post.town.contains(query, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

        workerOffers = combine(
            allPosts,
            _selectedTown,
            _selectedWorkerCategory,
            _kaziSearchQuery
        ) { posts, town, category, query ->
            posts.filter { post ->
                post.postType == PostType.WORKER_OFFER.value &&
                    (town == null || post.town.equals(town, ignoreCase = true)) &&
                    (category == null || post.jobTitle.equals(category, ignoreCase = true)) &&
                    (query.isBlank() ||
                        post.jobTitle.contains(query, ignoreCase = true) ||
                        post.description.contains(query, ignoreCase = true) ||
                        post.posterName.contains(query, ignoreCase = true) ||
                        post.town.contains(query, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

        myPosts = allPosts
            .map { posts -> posts.filter { it.isMine } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
    }

    fun refreshConnectivity(): Boolean = networkMonitor.refresh()

    fun observePostById(id: Long): Flow<JobPostEntity?> = repository.observePost(id)

    fun observePaymentForPost(postId: Long): Flow<PaymentRequestEntity?> =
        repository.observeLatestPaymentForPost(postId)

    private fun saveUserPhone(phone: String) {
        val clean = phone.trim()
        if (clean.isNotEmpty()) {
            prefs.edit().putString("user_phone", clean).apply()
            _savedUserPhone.value = clean
        }
    }

    fun setTownFilter(town: String?) {
        _selectedTown.value = town
    }

    fun setHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun setFundiSearchQuery(query: String) {
        _fundiSearchQuery.value = query
    }

    fun setKaziSearchQuery(query: String) {
        _kaziSearchQuery.value = query
    }

    fun setWorkerCategoryFilter(category: String?) {
        _selectedWorkerCategory.value = category
    }

    suspend fun submitCustomerPost(
        name: String,
        postType: PostType,
        town: String,
        phone: String,
        priceText: String,
        description: String
    ): PostSubmitResult {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val phoneDigits = cleanPhone.filter { it.isDigit() }
        val cleanDesc = description.trim()
        val price = priceText.filter { it.isDigit() }.toIntOrNull()

        if (cleanName.isEmpty()) return PostSubmitResult.Error("Tafadhali weka jina lako.")
        if (phoneDigits.length < 9) return PostSubmitResult.Error("Weka namba yako ya simu sahihi (mfano 0712345678).")
        if (price == null || price <= 0) return PostSubmitResult.Error("Weka bei halali ya kazi kwa KSH.")
        if (cleanDesc.isEmpty()) return PostSubmitResult.Error("Andika maelezo ya kazi.")

        saveUserPhone(cleanPhone)
        val entity = JobPostEntity(
            postType = postType.value,
            posterName = cleanName,
            jobTitle = postType.labelSwahili,
            town = town,
            priceKsh = price,
            phoneNumber = cleanPhone,
            description = cleanDesc,
            isMine = true
        )
        val id = repository.insertPost(entity)
        return PostSubmitResult.Success(id, "Kazi yako imepostiwa! Watu wote wanaiona sasa.")
    }

    suspend fun submitFundiRequest(
        name: String,
        jobTitle: String,
        town: String,
        priceText: String,
        phone: String,
        description: String
    ): PostSubmitResult {
        val cleanName = name.trim()
        val cleanJob = jobTitle.trim().ifEmpty { PostType.FUNDI_REQUEST.labelSwahili }
        val cleanPhone = phone.trim()
        val cleanDesc = description.trim()
        val price = priceText.filter { it.isDigit() }.toIntOrNull()

        if (cleanName.isEmpty()) return PostSubmitResult.Error("Tafadhali weka jina lako.")
        if (price == null || price <= 0) return PostSubmitResult.Error("Weka bei halali kwa KSH.")
        if (cleanPhone.filter { it.isDigit() }.length < 9) {
            return PostSubmitResult.Error("Weka namba ya simu sahihi (mfano 0712345678).")
        }
        if (cleanDesc.isEmpty()) return PostSubmitResult.Error("Andika maelezo ya kazi.")

        saveUserPhone(cleanPhone)
        val entity = JobPostEntity(
            postType = PostType.FUNDI_REQUEST.value,
            posterName = cleanName,
            jobTitle = cleanJob,
            town = town,
            priceKsh = price,
            phoneNumber = cleanPhone,
            description = cleanDesc,
            isMine = true
        )
        val id = repository.insertPost(entity)
        return PostSubmitResult.Success(id, "Tangazo lako la Natafuta Fundi limepostiwa!")
    }

    suspend fun submitWorkerOffer(
        name: String,
        skill: String,
        town: String,
        pricePerDayText: String,
        phone: String,
        description: String,
        selectedPhotoUri: Uri?
    ): PostSubmitResult {
        val cleanName = name.trim()
        val cleanSkill = skill.trim().ifEmpty { PostType.WORKER_OFFER.labelSwahili }
        val cleanPhone = phone.trim()
        val price = pricePerDayText.filter { it.isDigit() }.toIntOrNull()

        if (cleanName.isEmpty()) return PostSubmitResult.Error("Tafadhali weka jina lako.")
        if (price == null || price <= 0) return PostSubmitResult.Error("Weka malipo kwa KSH.")
        if (cleanPhone.filter { it.isDigit() }.length < 9) {
            return PostSubmitResult.Error("Weka namba ya simu sahihi (mfano 0712345678).")
        }

        saveUserPhone(cleanPhone)
        val savedPhotoPath = selectedPhotoUri?.let {
            PhotoStorageHelper.copyUriToInternalStorage(getApplication(), it)
        }

        val finalDescription = description.trim().ifEmpty {
            "Mimi ni $cleanSkill $town, KSH $price kwa siku. Niko tayari kwa kazi."
        }

        val entity = JobPostEntity(
            postType = PostType.WORKER_OFFER.value,
            posterName = cleanName,
            jobTitle = cleanSkill,
            town = town,
            priceKsh = price,
            phoneNumber = cleanPhone,
            description = finalDescription,
            photoPath = savedPhotoPath,
            isMine = true
        )
        val id = repository.insertPost(entity)
        return PostSubmitResult.Success(id, "Wasifu wako wa kutafuta kazi umewekwa!")
    }

    suspend fun submitMpesaCodeForApproval(
        post: JobPostEntity,
        mpesaCode: String,
        payerPhone: String
    ): PostSubmitResult {
        if (!networkMonitor.refresh()) {
            return PostSubmitResult.Error(
                "Malipo ya M-PESA yanahitaji mtandao (Data/Wi-Fi). Washa mtandao kisha jaribu tena."
            )
        }
        val latestPost = repository.getPostById(post.id) ?: post
        if (latestPost.isTaken) {
            return PostSubmitResult.Error(
                "Kazi hii tayari IMESHACHUKULIWA. Huwezi kulipia KSH 50 wala kuomba namba tena."
            )
        }
        val cleanPhone = payerPhone.trim()
        if (cleanPhone.filter { it.isDigit() }.length < 9) {
            return PostSubmitResult.Error("Weka namba yako uliyotumia kulipa (mfano 0712345678).")
        }
        val cleanCode = mpesaCode.trim().uppercase().filter { it.isLetterOrDigit() }
        if (cleanCode.length < 6) {
            return PostSubmitResult.Error("Weka Code sahihi ya M-Pesa (mfano QK7X123ABC).")
        }
        if (repository.isMpesaCodeUsed(cleanCode)) {
            return PostSubmitResult.Error("Code hii ya M-Pesa ($cleanCode) tayari imeshatumika. Weka code nyingine.")
        }

        saveUserPhone(cleanPhone)
        val reqId = repository.submitCodePaymentClaim(
            post = latestPost,
            payerName = "Mteja ($cleanPhone)",
            mpesaCode = cleanCode,
            payerPhone = cleanPhone
        )
        return PostSubmitResult.Success(
            reqId,
            "Imetumwa kwa Admin. Subiri dakika chache uthibitishe."
        )
    }

    fun approvePayment(request: PaymentRequestEntity) {
        viewModelScope.launch {
            repository.approvePaymentRequest(request)
        }
    }

    fun rejectPayment(requestId: Long) {
        viewModelScope.launch {
            repository.rejectPaymentRequest(requestId)
        }
    }

    fun setTakenStatus(postId: Long, isTaken: Boolean) {
        viewModelScope.launch {
            repository.setTakenStatus(postId, isTaken)
        }
    }

    fun deletePost(postId: Long) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    private fun getStartOfDayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}

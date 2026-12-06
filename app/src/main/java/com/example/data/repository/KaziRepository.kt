package com.example.data.repository

import com.example.data.local.JobPostDao
import com.example.data.local.JobPostEntity
import com.example.data.local.PaymentRequestDao
import com.example.data.local.PaymentRequestEntity
import com.example.data.model.PostType
import com.example.data.model.TaitaTown
import kotlinx.coroutines.flow.Flow

class KaziRepository(
    private val jobPostDao: JobPostDao,
    private val paymentRequestDao: PaymentRequestDao
) {

    val allPosts: Flow<List<JobPostEntity>> = jobPostDao.observeAllPosts()
    val allPaymentRequests: Flow<List<PaymentRequestEntity>> = paymentRequestDao.observeAllPaymentRequests()

    fun observePost(id: Long): Flow<JobPostEntity?> = jobPostDao.observePostById(id)

    suspend fun getPostById(id: Long): JobPostEntity? = jobPostDao.getPostById(id)

    fun observeLatestPaymentForPost(postId: Long): Flow<PaymentRequestEntity?> =
        paymentRequestDao.observeLatestForPost(postId)

    suspend fun ensureSeedData() {
        if (jobPostDao.countPosts() == 0) {
            val now = System.currentTimeMillis()
            val seedPosts = listOf(
                JobPostEntity(
                    postType = PostType.FUNDI_REQUEST.value,
                    posterName = "Mwamburi Juma",
                    jobTitle = "Fundi Maji",
                    town = TaitaTown.VOI.displayName,
                    priceKsh = 1500,
                    phoneNumber = "0712485930",
                    description = "Natafuta fundi wa maji Voi, 1500. Bomba la jikoni linavuja karibu na Sofia Estate, kazi ni ya haraka leo.",
                    createdAtMillis = now - 15 * 60_000L
                ),
                JobPostEntity(
                    postType = PostType.WORKER_OFFER.value,
                    posterName = "Beatrice Mwakio",
                    jobTitle = "Mama Fua",
                    town = TaitaTown.WUNDANYI.displayName,
                    priceKsh = 800,
                    phoneNumber = "0723914502",
                    description = "Mimi ni mama fua Wundanyi, 800 kwa siku. Nafua nguo kwa usafi, napiga pasi na kusafisha nyumba.",
                    createdAtMillis = now - 35 * 60_000L
                ),
                JobPostEntity(
                    postType = PostType.FUNDI_REQUEST.value,
                    posterName = "Grace Mghoi",
                    jobTitle = "Fundi Umeme",
                    town = TaitaTown.MWATATE.displayName,
                    priceKsh = 2500,
                    phoneNumber = "0798332145",
                    description = "Nahitaji fundi umeme Mwatate town kuweka sockets mpya mbili na taa za nje kwenye duka.",
                    createdAtMillis = now - 90 * 60_000L
                ),
                JobPostEntity(
                    postType = PostType.WORKER_OFFER.value,
                    posterName = "Kelvin Mwashigadi",
                    jobTitle = "Kubeba Mizigo",
                    town = TaitaTown.VOI.displayName,
                    priceKsh = 1000,
                    phoneNumber = "0745102938",
                    description = "Niko Voi SGR na mjini. Nabeba mizigo ya nyumba, duka na stoo kwa mkokoteni au pickup. Kazi safi na uaminifu.",
                    createdAtMillis = now - 2 * 3600_000L
                ),
                JobPostEntity(
                    postType = PostType.FUNDI_REQUEST.value,
                    posterName = "Samuel Mwadime",
                    jobTitle = "Shamba",
                    town = TaitaTown.TAVETA.displayName,
                    priceKsh = 700,
                    phoneNumber = "0711776543",
                    description = "Natafuta mtu wa kusafisha shamba na kupalilia mahindi Taveta karibu na Chala. Chakula cha mchana kipo.",
                    createdAtMillis = now - 3 * 3600_000L
                ),
                JobPostEntity(
                    postType = PostType.WORKER_OFFER.value,
                    posterName = "Peter Mwachofi",
                    jobTitle = "Kuosha Gari",
                    town = TaitaTown.MWATATE.displayName,
                    priceKsh = 600,
                    phoneNumber = "0728445566",
                    description = "Naosha magari na pikipiki Mwatate. Naweza kuja nyumbani kwako au ofisini na vifaa vyangu vyote.",
                    createdAtMillis = now - 4 * 3600_000L
                ),
                JobPostEntity(
                    postType = PostType.WORKER_OFFER.value,
                    posterName = "Josephine Wanjala",
                    jobTitle = "Kufua",
                    town = TaitaTown.TAVETA.displayName,
                    priceKsh = 750,
                    phoneNumber = "0700654321",
                    description = "Napatikana Taveta town kwa kazi za kufua nguo, mablanketi na usafi wa nyumba kila siku.",
                    createdAtMillis = now - 5 * 3600_000L
                ),
                JobPostEntity(
                    postType = PostType.FUNDI_REQUEST.value,
                    posterName = "Daniel Mwakazi",
                    jobTitle = "Fundi Ujenzi",
                    town = TaitaTown.WUNDANYI.displayName,
                    priceKsh = 1800,
                    phoneNumber = "0733889900",
                    description = "Natafuta fundi wa kujenga ukuta wa mawe Wundanyi karibu na Mbale. Malipo kila jioni kupitia M-Pesa.",
                    createdAtMillis = now - 6 * 3600_000L
                )
            )
            jobPostDao.insertAll(seedPosts)
        }
    }

    suspend fun insertPost(post: JobPostEntity): Long = jobPostDao.insertPost(post)

    suspend fun isMpesaCodeUsed(mpesaCode: String): Boolean {
        return paymentRequestDao.existsByMpesaCode(mpesaCode.trim().uppercase())
    }

    suspend fun submitCodePaymentClaim(
        post: JobPostEntity,
        payerName: String,
        mpesaCode: String,
        payerPhone: String
    ): Long {
        val request = PaymentRequestEntity(
            postId = post.id,
            payerName = payerName.trim(),
            mpesaCode = mpesaCode.trim().uppercase(),
            payerPhone = payerPhone.trim(),
            postTitle = post.jobTitle,
            postTown = post.town,
            posterName = post.posterName,
            amountKsh = 50,
            status = PaymentRequestEntity.STATUS_PENDING
        )
        return paymentRequestDao.insertPaymentRequest(request)
    }

    suspend fun approvePaymentRequest(request: PaymentRequestEntity) {
        paymentRequestDao.markApproved(request.id)
        jobPostDao.markPhoneUnlocked(request.postId, request.mpesaCode)
    }

    suspend fun rejectPaymentRequest(requestId: Long) {
        paymentRequestDao.markRejected(requestId)
    }

    suspend fun setTakenStatus(id: Long, isTaken: Boolean) = jobPostDao.updateTakenStatus(id, isTaken)

    suspend fun deletePost(id: Long) = jobPostDao.deleteById(id)
}

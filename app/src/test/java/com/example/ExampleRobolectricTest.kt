package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.PaymentRequestEntity
import com.example.data.repository.KaziRepository
import com.example.util.ContactActions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.shadows.ShadowNetworkInfo

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: KaziRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = KaziRepository(db.jobPostDao(), db.paymentRequestDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Kazi Taita`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Kazi Taita", context.getString(R.string.app_name))
    }

    @Test
    fun `seed data populates and KSH 50 code requires Admin approval`() = runTest {
        repository.ensureSeedData()
        val seeded = repository.allPosts.first()
        assertEquals(8, seeded.size)

        val targetPost = seeded.first()
        assertFalse(targetPost.isPhoneUnlocked)

        // Submit KSH 50 M-Pesa code -> stays PENDING and phone stays locked
        val reqId = repository.submitCodePaymentClaim(
            post = targetPost,
            payerName = "Mteja (0711223344)",
            mpesaCode = "QK7X123ABC",
            payerPhone = "0711223344"
        )
        assertTrue(repository.isMpesaCodeUsed("qk7x123abc"))
        assertFalse(repository.observePost(targetPost.id).first()!!.isPhoneUnlocked)

        val pendingReq = repository.allPaymentRequests.first().first { it.id == reqId }
        assertEquals(50, pendingReq.amountKsh)
        assertEquals(PaymentRequestEntity.STATUS_PENDING, pendingReq.status)

        // Admin approves -> phone becomes unlocked
        repository.approvePaymentRequest(pendingReq)
        val unlockedPost = repository.observePost(targetPost.id).first()!!
        assertTrue(unlockedPost.isPhoneUnlocked)

        // Rejection path on another post keeps phone locked
        val secondPost = seeded[1]
        val rejectReqId = repository.submitCodePaymentClaim(
            post = secondPost,
            payerName = "Mteja (0799887766)",
            mpesaCode = "QK9Z999XYZ",
            payerPhone = "0799887766"
        )
        repository.rejectPaymentRequest(rejectReqId)
        val rejectedReq = repository.allPaymentRequests.first().first { it.id == rejectReqId }
        assertEquals(PaymentRequestEntity.STATUS_REJECTED, rejectedReq.status)
        assertFalse(repository.observePost(secondPost.id).first()!!.isPhoneUnlocked)
    }

    @Test
    fun `contact helpers format KSH and mask phone as 07XX`() {
        assertEquals("KSH 1,500", ContactActions.formatKsh(1500))
        assertEquals("07** *** ***", ContactActions.maskPhoneNumber("0712345678"))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MainActivityLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Suppress("DEPRECATION")
    private fun setNetworkOnline(online: Boolean) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val shadowCm = Shadows.shadowOf(cm)
        if (online) {
            val networkInfo = ShadowNetworkInfo.newInstance(
                NetworkInfo.DetailedState.CONNECTED,
                ConnectivityManager.TYPE_MOBILE,
                0,
                true,
                true
            )
            shadowCm.setActiveNetworkInfo(networkInfo)
            val activeNet = cm.activeNetwork
            if (activeNet != null) {
                val caps = ShadowNetworkCapabilities.newInstance()
                val shadowCaps = Shadows.shadowOf(caps)
                shadowCaps.addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                shadowCaps.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                shadowCaps.addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                shadowCm.setNetworkCapabilities(activeNet, caps)
            }
        } else {
            val activeNet = cm.activeNetwork
            if (activeNet != null) {
                shadowCm.setNetworkCapabilities(activeNet, ShadowNetworkCapabilities.newInstance())
            }
            shadowCm.setActiveNetworkInfo(null)
        }
    }

    @Test
    fun `home design renders HD elements, works offline, enforces network only for payment, and unlocks on Admin approval`() {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Kazi Taita").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify exact restored HD second design elements + DOWNLOAD / INSTALL top button
        composeRule.onNodeWithText("Kazi Taita").assertIsDisplayed()
        composeRule.onNodeWithTag("network_status_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("download_install_button").assertIsDisplayed()
        composeRule.onNodeWithText("TAITA TAVETA COUNTY").assertIsDisplayed()
        composeRule.onNodeWithText("Pata Fundi au Kazi Kwa Haraka Leo").assertIsDisplayed()
        composeRule.onNodeWithTag("home_natafuta_fundi_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_natafuta_kazi_button").assertIsDisplayed()
        composeRule.onNodeWithText("Chagua Mji").assertIsDisplayed()
        composeRule.onNodeWithText("Matangazo ya Hivi Karibuni").assertIsDisplayed()

        // Tap DOWNLOAD / INSTALL -> opens APK share dialog, then close it
        composeRule.onNodeWithTag("download_install_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("download_install_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("share_apk_whatsapp_button").assertIsDisplayed()
        composeRule.onNodeWithText("Funga").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("download_install_dialog").fetchSemanticsNodes().isEmpty()
        }

        // Switch device Offline: posting & browsing still work 100% offline
        setNetworkOnline(false)

        // Navigate to Natafuta Fundi and post a new job offline
        composeRule.onNodeWithTag("home_natafuta_fundi_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("fab_post_fundi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("fab_post_fundi").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("fundi_name_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("fundi_name_input").performTextInput("Salim")
        composeRule.onNodeWithTag("fundi_job_input").performTextInput("Fundi Rangi")
        composeRule.onNodeWithTag("fundi_price_input").performTextInput("2000")
        composeRule.onNodeWithTag("fundi_phone_input").performTextInput("0712556677")
        composeRule.onNodeWithTag("fundi_desc_input").performTextInput("Kupaka rangi nyumba Voi")
        composeRule.onNodeWithTag("submit_fundi_post_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("submit_fundi_post_button").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Salim").fetchSemanticsNodes().isNotEmpty()
        }

        // Open the newly posted job -> starts as INAPATIKANA, phone is hidden, button says LIPA KSH 50 KUONA NAMBA
        composeRule.onAllNodesWithText("Salim").onFirst().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("details_phone_display").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("details_status_badge").assertIsDisplayed()
        composeRule.onAllNodesWithText("INAPATIKANA").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("details_phone_display").assertIsDisplayed()
        composeRule.onNodeWithTag("ona_namba_button").performScrollTo().performClick()

        // Payment screen shows Pochi la Biashara 0742736119 (*334#) steps and offline banner
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("mpesa_code_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("network_status_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("payment_offline_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("payment_offline_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Pochi la Biashara: 0742736119 • KSH 50")
            .assertIsDisplayed()
        composeRule.onNodeWithText(
            "1. Piga *334#",
            substring = true
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("payer_phone_input").performTextInput("0722334455")
        composeRule.onNodeWithTag("mpesa_code_input").performTextInput("QK7X50TEST")

        // Submitting M-PESA code while Offline is blocked
        composeRule.onNodeWithTag("submit_mpesa_code_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("payment_error_text").fetchSemanticsNodes().isNotEmpty()
        }

        // Turn Online and submit -> succeeds and waits for Admin verification
        setNetworkOnline(true)
        composeRule.onNodeWithTag("network_status_pill").performClick()
        composeRule.onNodeWithTag("submit_mpesa_code_button").performScrollTo().performClick()

        // Pending Admin approval state (phone stays hidden)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("payment_pending_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Imetumwa kwa Admin. Subiri dakika chache uthibitishe.")
            .assertIsDisplayed()

        // Back to Home -> Open Admin -> KUBALI
        composeRule.onNodeWithTag("payment_back_button").performClick()
        composeRule.onNodeWithTag("details_back_button").performClick()
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.onNodeWithTag("open_admin_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("KUBALI").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("KUBALI").onFirst().performClick()

        // Return to Fundi list -> reopen Salim's post -> phone 0712556677 is unlocked!
        composeRule.onNodeWithTag("admin_back_button").performClick()
        composeRule.onNodeWithTag("home_natafuta_fundi_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("0712556677").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Salim").onFirst().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("call_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("call_button").assertIsDisplayed()
    }

    @Test
    fun `marking job IMESHACHUKULIWA blocks KSH 50 payment and number request`() {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("INAPATIKANA").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Admin -> Matangazo tab -> mark first job (id=1) IMESHACHUKULIWA
        composeRule.onNodeWithTag("open_admin_button").performClick()
        composeRule.onNodeWithTag("admin_tab_posts").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("admin_toggle_taken_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_toggle_taken_1").performClick()

        // Back to Home and open the taken job -> KSH 50 button is gone, blocked notice is shown
        composeRule.onNodeWithTag("admin_back_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("job_card_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("job_card_1").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("details_taken_blocked_notice").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("details_taken_blocked_notice").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("ona_namba_button").fetchSemanticsNodes().size)
    }
}

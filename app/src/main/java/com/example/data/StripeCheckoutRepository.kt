package com.example.data

import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "StripeCheckoutRepo"
const val STRIPE_RETURN_DEEP_LINK = "kukinagym://stripe-return"

sealed interface StripeCheckoutLaunchResult {
    data class ReadyUrl(val url: String, val sessionId: String? = null) : StripeCheckoutLaunchResult
    data class ConfigurationRequired(val reasonPt: String) : StripeCheckoutLaunchResult
    data class Error(val messagePt: String) : StripeCheckoutLaunchResult
}

sealed interface StripeVerificationResult {
    data class Verified(val planKey: String, val sessionId: String?) : StripeVerificationResult
    data class Pending(val messagePt: String) : StripeVerificationResult
    data class Cancelled(val messagePt: String) : StripeVerificationResult
    data class Failed(val messagePt: String) : StripeVerificationResult
}

class StripeCheckoutRepository(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    fun publishableKey(): String = BuildConfig.STRIPE_PUBLISHABLE_KEY.trim()

    fun hasValidPublishableKey(): Boolean {
        val pk = publishableKey()
        return pk.startsWith("pk_live_") || pk.startsWith("pk_test_")
    }

    fun checkoutApiUrl(): String = BuildConfig.STRIPE_CHECKOUT_API_URL.trim().trimEnd('/')

    fun paymentLinkFor(planKey: String, annual: Boolean): String {
        val raw = when {
            planKey == "trainer" -> BuildConfig.STRIPE_PAYMENT_LINK_TRAINER_MONTHLY
            annual -> BuildConfig.STRIPE_PAYMENT_LINK_PRO_ANNUAL
            else -> BuildConfig.STRIPE_PAYMENT_LINK_PRO_MONTHLY
        }.trim()
        return if (raw.startsWith("https://")) raw else ""
    }

    fun isPaymentReady(): Boolean {
        if (!hasValidPublishableKey()) return false
        return checkoutApiUrl().startsWith("https://") ||
            BuildConfig.STRIPE_PAYMENT_LINK_PRO_MONTHLY.trim().startsWith("https://") ||
            BuildConfig.STRIPE_PAYMENT_LINK_PRO_ANNUAL.trim().startsWith("https://") ||
            BuildConfig.STRIPE_PAYMENT_LINK_TRAINER_MONTHLY.trim().startsWith("https://")
    }

    suspend fun startCheckout(
        planKey: String,
        annual: Boolean,
        customerEmail: String?,
        clientReferenceId: String
    ): StripeCheckoutLaunchResult {
        if (!hasValidPublishableKey()) {
            return StripeCheckoutLaunchResult.ConfigurationRequired(
                "Chave pública Stripe (STRIPE_PUBLISHABLE_KEY) ausente nos Secrets."
            )
        }

        val apiUrl = checkoutApiUrl()
        if (apiUrl.startsWith("https://")) {
            return createBackendCheckoutSession(apiUrl, planKey, annual, customerEmail, clientReferenceId)
        }

        val paymentLink = paymentLinkFor(planKey, annual)
        if (paymentLink.isNotBlank()) {
            val builder = Uri.parse(paymentLink).buildUpon()
                .appendQueryParameter("client_reference_id", "${clientReferenceId}_$planKey")
            if (!customerEmail.isNullOrBlank()) {
                builder.appendQueryParameter("prefilled_email", customerEmail.trim())
            }
            return StripeCheckoutLaunchResult.ReadyUrl(url = builder.build().toString())
        }

        return StripeCheckoutLaunchResult.ConfigurationRequired(
            "Por segurança da Stripe, a chave pública (pk_live) não permite gerar sessões de pagamento sozinha dentro do APK sem expor a chave secreta. Publica o endpoint em stripe-backend e adiciona a URL em STRIPE_CHECKOUT_API_URL nos Secrets para gerar o link automático da Stripe e redirecionar de volta para o app."
        )
    }

    private suspend fun createBackendCheckoutSession(
        apiUrl: String,
        planKey: String,
        annual: Boolean,
        customerEmail: String?,
        clientReferenceId: String
    ): StripeCheckoutLaunchResult = withContext(Dispatchers.IO) {
        try {
            val parsedApi = Uri.parse(apiUrl)
            val httpsOrigin = if (!parsedApi.scheme.isNullOrBlank() && !parsedApi.authority.isNullOrBlank()) {
                "${parsedApi.scheme}://${parsedApi.authority}"
            } else {
                apiUrl
            }
            val httpsReturnBase = "$httpsOrigin/stripe-return"
            val json = JSONObject().apply {
                put("planKey", planKey)
                put("annual", annual)
                put("publishableKey", publishableKey())
                put("clientReferenceId", clientReferenceId)
                if (!customerEmail.isNullOrBlank()) put("customerEmail", customerEmail.trim())
                put("returnAppUri", STRIPE_RETURN_DEEP_LINK)
                put("successUrl", "$httpsReturnBase?status=success&plan=$planKey&session_id={CHECKOUT_SESSION_ID}")
                put("cancelUrl", "$httpsReturnBase?status=cancel&plan=$planKey")
            }
            val endpoint = if (apiUrl.endsWith("/create-checkout-session")) apiUrl else "$apiUrl/create-checkout-session"
            val request = Request.Builder()
                .url(endpoint)
                .post(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext StripeCheckoutLaunchResult.Error("Servidor de pagamento respondeu ${resp.code}.")
                }
                val parsed = JSONObject(body)
                val url = parsed.optString("checkoutUrl").ifBlank { parsed.optString("url") }
                val sessionId = parsed.optString("sessionId").takeIf { it.isNotBlank() }
                if (!url.startsWith("https://")) {
                    return@withContext StripeCheckoutLaunchResult.Error("URL de checkout inválida devolvida pelo servidor.")
                }
                StripeCheckoutLaunchResult.ReadyUrl(url = url, sessionId = sessionId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed creating Stripe Checkout session", e)
            StripeCheckoutLaunchResult.Error("Falha de rede ao iniciar pagamento seguro: ${e.localizedMessage ?: "tenta novamente"}")
        }
    }

    suspend fun verifyCheckoutSession(sessionId: String, fallbackPlanKey: String): StripeVerificationResult {
        val apiUrl = checkoutApiUrl()
        if (!apiUrl.startsWith("https://")) {
            return StripeVerificationResult.Pending(
                "Não foi possível confirmar automaticamente o pagamento sem o endpoint de verificação (STRIPE_CHECKOUT_API_URL)."
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val base = if (apiUrl.endsWith("/verify-checkout-session")) apiUrl else "$apiUrl/verify-checkout-session"
                val url = Uri.parse(base).buildUpon()
                    .appendQueryParameter("session_id", sessionId)
                    .build()
                    .toString()
                val request = Request.Builder().url(url).get().build()
                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext StripeVerificationResult.Failed("Erro ${resp.code} ao validar sessão Stripe.")
                    }
                    val parsed = JSONObject(body)
                    val paid = parsed.optBoolean("paid", false) ||
                        parsed.optString("paymentStatus").equals("paid", ignoreCase = true) ||
                        parsed.optString("status").equals("complete", ignoreCase = true)
                    val plan = parsed.optString("planKey").ifBlank { fallbackPlanKey }
                    if (paid) {
                        StripeVerificationResult.Verified(planKey = plan, sessionId = sessionId)
                    } else {
                        StripeVerificationResult.Pending("Pagamento ainda pendente de confirmação pela Stripe.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed verifying Stripe session", e)
                StripeVerificationResult.Failed("Erro de rede ao validar pagamento: ${e.localizedMessage ?: "tenta novamente"}")
            }
        }
    }
}

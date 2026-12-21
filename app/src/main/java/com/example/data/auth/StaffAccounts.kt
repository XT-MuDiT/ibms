package com.example.data.auth

import com.example.ui.util.tx
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Staff logins the boss makes for each staff member: a Login ID (mobile number, a name or an email)
 * and a 6-digit PIN or a password. Behind it is a normal Firebase email/password account.
 *
 * - The boss creates it through a second, separate FirebaseApp, so the boss stays signed in.
 * - The new account writes its own PENDING member link (allowed by firestore.rules), then the boss
 *   approves it with the screens the staff may open.
 * - The account's display name carries the owner UID ("Ramesh|vf:<ownerUid>"), so a staff phone knows
 *   which shop to open right after login, even after a fresh install.
 *
 * Needs "Email/Password" turned on once in Firebase Console → Authentication → Sign-in method.
 */
object StaffAccounts {
    private const val TAG = "StaffAccounts"
    private const val SECONDARY_APP = "ibms-staff-maker"
    private const val MARKER = "|vf:"
    private const val STAFF_EMAIL_DOMAIN = "staff.ibms-app.example.com"
    private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
    private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

    const val MIN_SECRET = 6

    /** Shop UID hidden in a staff account's display name, or null for a normal (boss) account. */
    fun ownerUidFrom(displayName: String?): String? {
        val raw = displayName.orEmpty()
        val idx = raw.indexOf(MARKER)
        if (idx < 0) return null
        return raw.substring(idx + MARKER.length).trim().takeIf { it.isNotBlank() && it.all { c -> c.isLetterOrDigit() || c == '_' || c == '-' } }
    }

    /** Display name without the hidden shop UID. */
    fun cleanName(displayName: String?): String = displayName.orEmpty().substringBefore(MARKER).trim()

    /**
     * Turns what the boss typed into the Login ID the staff will type:
     * a mobile number keeps its last 10 digits; an email stays as it is; a name gets the shop code
     * added (ramesh → ramesh.ab12cd) so two shops can both have a "ramesh".
     */
    fun normalizeLoginId(raw: String, shopCode: String): String {
        val t = raw.trim().lowercase()
        if (t.isBlank()) return ""
        if (t.contains("@")) return t.replace(" ", "")
        val digits = t.filter(Char::isDigit)
        if (digits.length >= 10 && digits.length == t.count { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
            return digits.takeLast(10)
        }
        val base = t.filter { it.isLetterOrDigit() || it == '.' || it == '_' || it == '-' }.trim('.', '_', '-')
        if (base.isBlank()) return ""
        val code = shopCode.lowercase().filter(Char::isLetterOrDigit)
        return if (code.isNotBlank() && !base.endsWith(".$code")) "$base.$code" else base
    }

    /** What the staff types on the login screen, read the same way (no shop code added). */
    fun loginIdAsTyped(raw: String): String {
        val t = raw.trim().lowercase()
        if (t.contains("@")) return t.replace(" ", "")
        val digits = t.filter(Char::isDigit)
        if (digits.length >= 10 && digits.length == t.count { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
            return digits.takeLast(10)
        }
        return t.filter { it.isLetterOrDigit() || it == '.' || it == '_' || it == '-' }
    }

    fun emailFor(loginId: String): String =
        if (loginId.contains("@")) loginId else "$loginId@$STAFF_EMAIL_DOMAIN"

    /** A random 6-digit PIN that avoids easy patterns like 123456 or 111111. */
    fun suggestPin(): String {
        while (true) {
            val pin = (0 until 6).map { Random.nextInt(0, 10) }.joinToString("")
            val allSame = pin.all { it == pin[0] }
            val ascending = "0123456789".contains(pin)
            val descending = "9876543210".contains(pin)
            if (!allSame && !ascending && !descending) return pin
        }
    }

    /** Short, plain Hinglish for the errors people actually hit. */
    fun friendlyError(e: Throwable?): String {
        val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
        return when {
            e is FirebaseNetworkException -> tx("Internet nahi hai. Net chalu karke dobara try karo.", "No internet. Turn on data and try again.")
            code == "ERROR_OPERATION_NOT_ALLOWED" ->
                tx("Staff login abhi band hai. Malik ko bolo: Firebase Console → Authentication → Sign-in method → Email/Password ON karein.", "Staff login is off. Ask the owner to turn on Email/Password in Firebase Console → Authentication → Sign-in method.")
            e is FirebaseAuthInvalidUserException -> tx("Ye Login ID nahi mila. Malik se sahi ID poochho.", "Login ID not found. Ask the owner for the right ID.")
            e is FirebaseAuthInvalidCredentialsException -> tx("Login ID ya PIN galat hai.", "Login ID or PIN is wrong.")
            e is FirebaseAuthUserCollisionException -> tx("Ye Login ID pehle se kisi aur ke paas hai. Doosra ID rakho.", "This Login ID is taken. Choose another.")
            code == "ERROR_TOO_MANY_REQUESTS" -> tx("Bahut baar galat try hua. Thodi der baad try karo.", "Too many wrong tries. Try again later.")
            code == "ERROR_WEAK_PASSWORD" -> tx("PIN/Password kam se kam $MIN_SECRET ka rakho.", "PIN/Password must be at least $MIN_SECRET long.")
            code == "ERROR_INVALID_EMAIL" -> tx("Login ID theek nahi hai. Sirf mobile number, naam ya email likho.", "Login ID is not valid. Use a mobile number, name or email.")
            else -> e?.localizedMessage ?: tx("Kuch gadbad hui. Dobara try karo.", "Something went wrong. Try again.")
        }
    }

    private fun secondaryApp(context: Context): FirebaseApp {
        FirebaseApp.getApps(context).firstOrNull { it.name == SECONDARY_APP }?.let { return it }
        val primary = FirebaseApp.getInstance()
        val app = FirebaseApp.initializeApp(context, primary.options, SECONDARY_APP)
        installAppCheck(context, primary, app)
        return app
    }

    /** Same App Check provider as the main app (and, in debug builds, the same debug secret). */
    private fun installAppCheck(context: Context, primary: FirebaseApp, app: FirebaseApp) {
        try {
            if (BuildConfig.DEBUG && !BuildConfig.APPCHECK_USE_RECAPTCHA) {
                val secret = context.getSharedPreferences("$DEBUG_STORE_PREFIX${primary.persistenceKey}", Context.MODE_PRIVATE)
                    .getString(DEBUG_SECRET_KEY, null)
                if (!secret.isNullOrBlank()) {
                    context.getSharedPreferences("$DEBUG_STORE_PREFIX${app.persistenceKey}", Context.MODE_PRIVATE)
                        .edit()
                        .putString(DEBUG_SECRET_KEY, secret)
                        .commit()
                }
                FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            } else {
                val resId = context.resources.getIdentifier("recaptcha_site_key", "string", context.packageName)
                val siteKey = if (resId != 0) context.getString(resId) else ""
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "App Check for staff maker: ${e.message}")
        }
    }

    /**
     * Creates (or re-uses, when the same ID + PIN are given again) the staff's login and files its
     * PENDING member link under the owner's shop. Returns the staff account's UID.
     */
    suspend fun createLogin(
        context: Context,
        databaseId: String,
        ownerUid: String,
        loginId: String,
        secret: String,
        staffName: String,
        phone: String,
        role: String
    ): Result<String> {
        if (loginId.isBlank()) return Result.failure(IllegalArgumentException(tx("Login ID likho (mobile number ya naam).", "Enter a Login ID (mobile number or name).")))
        if (secret.length < MIN_SECRET) return Result.failure(IllegalArgumentException(tx("PIN/Password kam se kam $MIN_SECRET ka rakho.", "PIN/Password must be at least $MIN_SECRET long.")))
        val app = try {
            secondaryApp(context)
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val auth = FirebaseAuth.getInstance(app)
        val email = emailFor(loginId)
        return try {
            val result = try {
                auth.createUserWithEmailAndPassword(email, secret).await()
            } catch (collision: FirebaseAuthUserCollisionException) {
                // Same ID made earlier: only works again if the same PIN is given.
                try {
                    auth.signInWithEmailAndPassword(email, secret).await()
                } catch (_: Exception) {
                    throw collision
                }
            }
            val user = result.user ?: throw IllegalStateException(tx("Account nahi bana", "Account not created"))
            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName("${staffName.trim().take(60)}$MARKER$ownerUid")
                    .build()
            ).await()

            val db = FirebaseFirestore.getInstance(app, databaseId)
            val link = db.collection("users").document(ownerUid).collection("memberLinks").document(user.uid)
            val existing = runCatching { link.get().await() }.getOrNull()
            if (existing != null && existing.exists()) {
                runCatching { link.delete().await() }
            }
            link.set(
                mapOf(
                    "userId" to ownerUid,
                    "authUid" to user.uid,
                    "name" to staffName.trim().take(100).ifBlank { "Staff" },
                    "email" to loginId.take(120),
                    "phone" to phone.trim().take(20),
                    "role" to role.ifBlank { "STAFF" }.take(30),
                    "pin" to "",
                    "passwordHash" to "",
                    "verificationStatus" to "PENDING",
                    "allowedScreens" to emptyList<String>(),
                    "isActive" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(user.uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "createLogin failed: ${e.message}")
            Result.failure(IllegalStateException(friendlyError(e), e))
        } finally {
            runCatching { auth.signOut() }
        }
    }
}

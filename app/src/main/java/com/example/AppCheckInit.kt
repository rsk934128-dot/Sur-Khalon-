package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun ensureFirebaseInitialized(context: Context): Boolean {
    val appContext = context.applicationContext ?: context
    return try {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            true
        } else {
            val initialized = FirebaseApp.initializeApp(appContext)
            if (initialized == null) {
                Log.e(
                    TAG,
                    "FirebaseApp.initializeApp returned null. Ensure app/google-services.json is included in the build for package ${appContext.packageName}."
                )
                false
            } else {
                true
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize FirebaseApp", e)
        false
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext ?: context
        if (!ensureFirebaseInitialized(appContext)) {
            Log.e(TAG, "Skipping App Check setup because FirebaseApp is not initialized.")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = appContext.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Must use commit() synchronously before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = appContext.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                appContext.packageName
            )
            if (resId != 0) {
                val siteKey = appContext.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private const val TOKEN_STORE_PREFIX = "com.google.firebase.appcheck.store."

private val UUID_REGEX = Regex(
    "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
)

data class FirebaseDiagnosticInfo(
    val projectId: String,
    val mobileSdkAppId: String,
    val packageName: String,
)

fun getFirebaseDiagnosticInfo(context: Context): FirebaseDiagnosticInfo? {
    val appContext = context.applicationContext ?: context
    return try {
        if (!ensureFirebaseInitialized(appContext)) return null
        val options = FirebaseApp.getInstance().options
        FirebaseDiagnosticInfo(
            projectId = options.projectId.orEmpty(),
            mobileSdkAppId = options.applicationId,
            packageName = appContext.packageName,
        )
    } catch (e: Exception) {
        Log.e(TAG, "Failed to read Firebase diagnostic info", e)
        null
    }
}

private fun debugStorePrefs(context: Context): android.content.SharedPreferences? {
    val appContext = context.applicationContext ?: context
    if (!ensureFirebaseInitialized(appContext)) return null
    val persistenceKey = FirebaseApp.getInstance().persistenceKey
    return appContext.getSharedPreferences(
        "$DEBUG_STORE_PREFIX$persistenceKey",
        Context.MODE_PRIVATE
    )
}

fun isValidDebugTokenUuid(token: String): Boolean = UUID_REGEX.matches(token.trim())

fun getCurrentAppCheckDebugToken(context: Context): String? {
    if (!BuildConfig.DEBUG) return null
    return try {
        debugStorePrefs(context)?.getString(DEBUG_SECRET_KEY, null)?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to read App Check debug token", e)
        null
    }
}

fun saveAppCheckDebugToken(context: Context, token: String): Boolean {
    if (!BuildConfig.DEBUG) return false
    val appContext = context.applicationContext ?: context
    val trimmed = token.trim()
    if (trimmed.isEmpty()) return false
    return try {
        if (!ensureFirebaseInitialized(appContext)) return false
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val saved = appContext.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
            .edit()
            .putString(DEBUG_SECRET_KEY, trimmed)
            .commit()
        // Clear cached App Check token so the fresh process immediately exchanges the new debug secret.
        appContext.getSharedPreferences(
            "$TOKEN_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
            .edit()
            .clear()
            .commit()
        saved
    } catch (e: Exception) {
        Log.e(TAG, "Failed to save App Check debug token", e)
        false
    }
}

fun testAppCheckToken(context: Context, onResult: (Result<String>) -> Unit) {
    val appContext = context.applicationContext ?: context
    if (!ensureFirebaseInitialized(appContext)) {
        onResult(Result.failure(IllegalStateException("FirebaseApp is not initialized.")))
        return
    }
    FirebaseAppCheck.getInstance()
        .getAppCheckToken(true)
        .addOnSuccessListener { result ->
            val tokenPreview = result.token.take(16)
            onResult(Result.success(tokenPreview))
        }
        .addOnFailureListener { error ->
            Log.e(TAG, "App Check token test failed", error)
            onResult(Result.failure(error))
        }
}

fun restartAppProcess(context: Context) {
    val appContext = context.applicationContext ?: context
    val launchIntent = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        appContext.startActivity(launchIntent)
        Runtime.getRuntime().exit(0)
    }
}

fun isAppCheckErrorMessage(message: String?): Boolean {
    if (message.isNullOrBlank()) return false
    val lower = message.lowercase()
    return "app check" in lower ||
        "appcheck" in lower ||
        "debug token" in lower ||
        "recaptcha" in lower ||
        "ডিবাগ টোকেন" in lower ||
        "অ্যাপ চেক" in lower
}

fun isAppCheckError(throwable: Throwable?): Boolean {
    var current = throwable
    while (current != null) {
        if (isAppCheckErrorMessage(current.message)) return true
        current = current.cause
    }
    return false
}

fun formatAiErrorMessage(
    throwable: Throwable?,
    isBangla: Boolean,
    fallback: String,
): String {
    if (isAppCheckError(throwable)) {
        val rawDetail = throwable?.message?.trim().orEmpty()
        return if (BuildConfig.DEBUG) {
            val base = if (isBangla) {
                "Firebase App Check টোকেন অনুমোদিত নয়। নিচের 'App Check সেটআপ' বাটনে ট্যাপ করে সঠিক অ্যাপ ID যাচাই করুন, ডিবাগ টোকেন টেস্ট করুন অথবা সেভ করে অ্যাপ রিস্টার্ট করুন।"
            } else {
                "Firebase App Check token was rejected. Tap \"Fix App Check\" below to verify the exact Firebase App ID, test your token live, or save & restart the app."
            }
            if (rawDetail.isNotBlank()) "$base\n($rawDetail)" else base
        } else {
            if (isBangla) {
                "Firebase App Check যাচাইকরণ ব্যর্থ হয়েছে। ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা নিবন্ধিত Release APK ও সঠিক reCAPTCHA কনফিগারেশন দিয়ে পুনরায় চেষ্টা করুন।"
            } else {
                "Firebase App Check verification failed. Please check your internet connection or reinstall a properly configured Release APK with a valid reCAPTCHA site key."
            }
        }
    }
    return throwable?.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
}



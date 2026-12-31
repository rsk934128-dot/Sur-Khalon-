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

private fun debugStorePrefs(context: Context): android.content.SharedPreferences? {
    val appContext = context.applicationContext ?: context
    if (!ensureFirebaseInitialized(appContext)) return null
    val persistenceKey = FirebaseApp.getInstance().persistenceKey
    return appContext.getSharedPreferences(
        "$DEBUG_STORE_PREFIX$persistenceKey",
        Context.MODE_PRIVATE
    )
}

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
    val trimmed = token.trim()
    if (trimmed.isEmpty()) return false
    return try {
        debugStorePrefs(context)
            ?.edit()
            ?.putString(DEBUG_SECRET_KEY, trimmed)
            ?.commit()
            ?: false
    } catch (e: Exception) {
        Log.e(TAG, "Failed to save App Check debug token", e)
        false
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
        return if (BuildConfig.DEBUG) {
            if (isBangla) {
                "Firebase App Check টোকেন অনুমোদিত নয়। এটি একটি Debug বিল্ড—নিচের 'App Check সেটআপ' বাটনে ট্যাপ করে আপনার ডিবাগ টোকেন কপি বা সংরক্ষণ করুন এবং অ্যাপটি পুনরায় চালু করুন।"
            } else {
                "Firebase App Check token is not registered for this Debug build. Tap \"Fix App Check\" below to copy your device debug token or paste a registered token, then restart the app."
            }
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


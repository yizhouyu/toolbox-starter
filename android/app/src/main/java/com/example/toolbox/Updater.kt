package com.example.toolbox

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Automatic updates without an app store (README step 2). Off when updateUrl in gradle.properties is empty:
 * then nothing here runs and the app shows no update UI.
 *
 * Checks update.json when the app comes to the front (at most once an hour). "Update" downloads the APK, checks
 * its sha256 (UpdateFeed) and hands it to Android, which shows its own "Do you want to update this app?" dialog.
 */
class Updater(private val context: Context, private val scope: CoroutineScope) {
    val enabled = BuildConfig.UPDATE_URL.isNotBlank()
    /** http:// only for testing against a server on your computer (debug builds) */
    private val allowHttp = BuildConfig.DEBUG
    private val prefs = context.getSharedPreferences("update", Context.MODE_PRIVATE)

    /** A newer version than the one running, or null. */
    var available by mutableStateOf<Update?>(null)
        private set
    var checking by mutableStateOf(false)
        private set
    /** 0..1 while downloading */
    var progress by mutableStateOf<Float?>(null)
        private set
    /** The answer to the last thing you asked for: up to date, failed because …, confirm in the dialog … */
    var message by mutableStateOf("")
        private set
    /** [message] reports a failure (shown in red) */
    var failed by mutableStateOf(false)
        private set

    private fun say(text: String, failure: Boolean = false) { message = text; failed = failure }

    init {
        // the last update.json is kept, so "Version x is available" is still there after the app restarts
        if (enabled) available = prefs.getString("latest", null)
            ?.let { runCatching { UpdateFeed.parse(it, BuildConfig.UPDATE_URL, allowHttp) }.getOrNull() }
            ?.takeIf { it.versionCode > BuildConfig.VERSION_CODE }
    }

    fun checkIfDue() {
        if (enabled && System.currentTimeMillis() - prefs.getLong("lastCheck", 0) > 60 * 60_000L) check(asked = false)
    }

    fun check(asked: Boolean = true) {
        if (!enabled || checking) return
        checking = true
        if (asked) say("")
        scope.launch {
            try {
                val json = withContext(Dispatchers.IO) { UpdateFeed.fetchJson(BuildConfig.UPDATE_URL, allowHttp) }
                val u = UpdateFeed.parse(json, BuildConfig.UPDATE_URL, allowHttp)
                prefs.edit().putLong("lastCheck", System.currentTimeMillis()).putString("latest", json).apply()
                available = u.takeIf { it.versionCode > BuildConfig.VERSION_CODE }
                if (asked && available == null) say(context.getString(R.string.update_latest, BuildConfig.VERSION_NAME))
            } catch (e: Exception) {
                // an automatic check stays quiet; one you asked for says why
                if (asked) say(context.getString(R.string.update_check_failed, e.message ?: e.javaClass.simpleName), failure = true)
            } finally {
                checking = false
            }
        }
    }

    /** Android asks once per app: "Allow from this source" (install unknown apps). Re-read in [onResume]. */
    var mayInstall by mutableStateOf(false)
        private set

    /** MainActivity.onResume: you may be back from the switch that lets this app install updates. */
    fun onResume() {
        if (enabled) mayInstall = context.packageManager.canRequestPackageInstalls()
    }

    fun openInstallPermission(from: Context) {
        from.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
    }

    fun install() {
        val u = available ?: return
        if (progress != null) return
        scope.launch {
            try {
                progress = 0f
                say("")
                val apk = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "updates").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
                    UpdateFeed.download(u, File(dir, "update.apk")) { p -> progress = p }
                }
                withContext(Dispatchers.IO) { handToAndroid(apk) }
                say(context.getString(R.string.update_confirm))
            } catch (e: ChecksumMismatch) {
                say(context.getString(R.string.update_bad_checksum), failure = true)
            } catch (e: Exception) {
                say(context.getString(R.string.update_failed, e.message ?: e.javaClass.simpleName), failure = true)
            } finally {
                progress = null
            }
        }
    }

    private fun handToAndroid(apk: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(apk.length())
        }
        val id = installer.createSession(params)
        installer.openSession(id).use { s ->
            s.openWrite("base.apk", 0, apk.length()).use { out -> apk.inputStream().use { it.copyTo(out) }; s.fsync(out) }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            val done = PendingIntent.getBroadcast(context, id, Intent(context, InstallResult::class.java), flags)
            s.commit(done.intentSender)
        }
    }

    fun onInstallResult(status: Int, detail: String?) {
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> say(context.getString(R.string.update_confirm))
            PackageInstaller.STATUS_SUCCESS -> say("")
            else -> say(context.getString(R.string.update_failed, detail ?: "status $status"), failure = true)
        }
    }
}

/** Android's answer to the install: show its confirmation dialog when it asks for one, report everything else. */
class InstallResult : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            @Suppress("DEPRECATION")
            val confirm = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                          else intent.getParcelableExtra(Intent.EXTRA_INTENT)
            confirm?.let { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        (context.applicationContext as App).updater.onInstallResult(status, intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE))
    }
}

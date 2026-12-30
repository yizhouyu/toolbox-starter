package com.example.toolbox

import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest

/** What update.json says (scripts/release.sh writes it). */
data class Update(val versionCode: Int, val versionName: String, val notes: String, val apkUrl: String, val sha256: String)

/** The downloaded file is not the one update.json describes: it is deleted and never installed. */
class ChecksumMismatch : IOException("sha256 mismatch")

/**
 * Reading update.json and downloading the APK it points to. No Android classes here, so the unit tests can run it.
 *
 * Safety: the file must match the sha256 in update.json, or it is thrown away. Android itself then refuses to
 * install it over this app unless it is signed with the same key, and always asks you to confirm.
 */
object UpdateFeed {
    /** [feedUrl] is where update.json came from; a relative "apk" is resolved against it. */
    fun parse(json: String, feedUrl: String, allowHttp: Boolean = false): Update {
        val j = JSONObject(json)
        val apk = URI(feedUrl).resolve(j.getString("apk")).toString()
        val sha = j.getString("sha256").lowercase()
        require(Regex("[0-9a-f]{64}").matches(sha)) { "sha256 is not 64 hex digits" }
        require(apk.startsWith("https://") || allowHttp) { "the APK address must start with https://" }
        return Update(j.getInt("versionCode"), j.getString("versionName"), j.optString("notes"), apk, sha)
    }

    fun fetch(feedUrl: String, allowHttp: Boolean = false): Update = parse(fetchJson(feedUrl, allowHttp), feedUrl, allowHttp)

    /** update.json as text (the app keeps the last one, see Updater). */
    fun fetchJson(feedUrl: String, allowHttp: Boolean = false): String {
        require(feedUrl.startsWith("https://") || allowHttp) { "updateUrl must start with https://" }
        return String(get(feedUrl).use { it.readBytes() })
    }

    /** Download [u]'s APK into [dest] and check its sha256. Throws [ChecksumMismatch] (and deletes [dest]) if it differs. */
    fun download(u: Update, dest: File, progress: (Float) -> Unit = {}): File {
        val md = MessageDigest.getInstance("SHA-256")
        val conn = URL(u.apkUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 30_000
        try {
            if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                dest.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        md.update(buf, 0, n)
                        done += n
                        if (total > 0) progress(done.toFloat() / total)
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        val sha = md.digest().joinToString("") { "%02x".format(it) }
        if (sha != u.sha256) {
            dest.delete()
            throw ChecksumMismatch()
        }
        return dest
    }

    private fun get(url: String): java.io.InputStream {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 20_000
        if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
        return conn.inputStream
    }
}

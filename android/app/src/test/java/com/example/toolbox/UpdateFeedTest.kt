package com.example.toolbox

import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest

/** update.json and the APK download, against a small web server on this computer (no real hosting involved). */
class UpdateFeedTest {
    private val apk = "pretend this is an APK".toByteArray()
    private val goodSha = MessageDigest.getInstance("SHA-256").digest(apk).joinToString("") { "%02x".format(it) }
    private lateinit var server: HttpServer
    private lateinit var base: String
    private val files = mutableMapOf<String, ByteArray>()

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            val body = files[ex.requestURI.path]
            if (body == null) ex.sendResponseHeaders(404, -1)
            else { ex.sendResponseHeaders(200, body.size.toLong()); ex.responseBody.use { it.write(body) } }
            ex.close()
        }
        server.start()
        base = "http://127.0.0.1:${server.address.port}"
        files["/app.apk"] = apk
    }

    @After
    fun stop() = server.stop(0)

    private fun feed(sha: String) =
        """{"versionCode": 2, "versionName": "1.1", "notes": "test", "apk": "app.apk", "sha256": "$sha"}"""

    @Test
    fun readsUpdateJsonAndResolvesTheApkNextToIt() {
        files["/update.json"] = feed(goodSha).toByteArray()
        val u = UpdateFeed.fetch("$base/update.json", allowHttp = true)
        assertEquals(2, u.versionCode)
        assertEquals("1.1", u.versionName)
        assertEquals("$base/app.apk", u.apkUrl)
    }

    @Test
    fun keepsTheApkWhenTheChecksumMatches() {
        val u = UpdateFeed.parse(feed(goodSha), "$base/update.json", allowHttp = true)
        val f = UpdateFeed.download(u, File.createTempFile("update", ".apk"))
        assertTrue(f.readBytes().contentEquals(apk))
        f.delete()
    }

    @Test
    fun refusesAndDeletesTheApkWhenTheChecksumIsWrong() {
        val u = UpdateFeed.parse(feed("0".repeat(64)), "$base/update.json", allowHttp = true)
        val dest = File.createTempFile("update", ".apk")
        assertThrows(ChecksumMismatch::class.java) { UpdateFeed.download(u, dest) }
        assertFalse("a file that failed the check must not stay around to be installed", dest.exists())
    }

    @Test
    fun refusesUpdateJsonWithoutAProperChecksum() {
        assertThrows(IllegalArgumentException::class.java) { UpdateFeed.parse(feed(""), "$base/update.json", allowHttp = true) }
        assertThrows(IllegalArgumentException::class.java) { UpdateFeed.parse(feed("abc123"), "$base/update.json", allowHttp = true) }
    }

    @Test
    fun releaseBuildsOnlyUseHttps() {
        assertThrows(IllegalArgumentException::class.java) { UpdateFeed.fetch("$base/update.json") }
        assertThrows(IllegalArgumentException::class.java) { UpdateFeed.parse(feed(goodSha), "$base/update.json") }
        val u = UpdateFeed.parse(feed(goodSha), "https://example.com/releases/update.json")
        assertEquals("https://example.com/releases/app.apk", u.apkUrl)
    }
}

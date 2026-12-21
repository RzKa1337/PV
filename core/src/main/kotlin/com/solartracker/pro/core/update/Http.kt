package com.solartracker.pro.core.update

import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI

/** A streamed HTTP response; close it when done. */
class HttpResponse(
    val code: Int,
    val headers: Map<String, List<String>>,
    val body: InputStream,
    private val onClose: () -> Unit = {},
) : Closeable {
    fun header(name: String): String? = headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()
    override fun close() {
        runCatching { body.close() }
        onClose()
    }
}

fun interface HttpClient {
    /** Performs a GET without following redirects. */
    @Throws(IOException::class)
    fun get(url: String, headers: Map<String, String>): HttpResponse

    /** POST with a request body (JSON APIs); clients that only read files do not support it. */
    @Throws(IOException::class)
    fun post(url: String, headers: Map<String, String>, body: String): HttpResponse =
        throw IOException("POST not supported by this client")
}

/** [HttpClient] on top of [HttpURLConnection] (works on the JVM and on Android). */
class UrlConnectionHttpClient(
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 30_000,
) : HttpClient {
    override fun get(url: String, headers: Map<String, String>): HttpResponse {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = connectTimeoutMs
        connection.readTimeout = readTimeoutMs
        headers.forEach { (k, v) -> connection.setRequestProperty(k, v) }
        val code = connection.responseCode
        val body = (if (code >= 400) connection.errorStream else connection.inputStream) ?: ByteArrayInputStream(ByteArray(0))
        val responseHeaders = connection.headerFields.filterKeys { it != null }
        return HttpResponse(code, responseHeaders, body) { connection.disconnect() }
    }

    override fun post(url: String, headers: Map<String, String>, body: String): HttpResponse {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = connectTimeoutMs
        connection.readTimeout = readTimeoutMs
        connection.requestMethod = "POST"
        connection.doOutput = true
        headers.forEach { (k, v) -> connection.setRequestProperty(k, v) }
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = (if (code >= 400) connection.errorStream else connection.inputStream) ?: ByteArrayInputStream(ByteArray(0))
        val responseHeaders = connection.headerFields.filterKeys { it != null }
        return HttpResponse(code, responseHeaders, stream) { connection.disconnect() }
    }
}

class UpdateException(message: String, cause: Throwable? = null) : IOException(message, cause)

internal fun URI.sameOrigin(other: URI): Boolean {
    fun URI.effectivePort() = if (port != -1) port else if (scheme.equals("https", true)) 443 else 80
    return host != null && host.equals(other.host, true) && scheme.equals(other.scheme, true) &&
        effectivePort() == other.effectivePort() && other.rawUserInfo == null
}

/**
 * GET that follows redirects manually. The Authorization header is only sent to the original host:
 * GitHub redirects asset downloads to a storage host with a signed URL, and the user's token must
 * never leak there.
 */
fun HttpClient.getFollowingRedirects(url: String, headers: Map<String, String>, maxRedirects: Int = 5): HttpResponse {
    var current = url
    val original = URI(url)
    var authenticated = headers.keys.any { it.equals("Authorization", true) }
    repeat(maxRedirects + 1) {
        authenticated = authenticated && original.sameOrigin(URI(current))
        val requestHeaders = if (authenticated) headers else headers.filterKeys { !it.equals("Authorization", true) }
        var response = get(current, requestHeaders)
        // Public releases remain readable when a previously saved token expires.
        if (response.code == 401 && authenticated) {
            authenticated = false
            response.close()
            response = get(current, requestHeaders.filterKeys { !it.equals("Authorization", true) })
            if (response.code == 404 || response.code == 401) {
                response.close()
                throw UpdateException("GitHub odrzucił token (HTTP 401). Sprawdź repozytorium i dostęp do niego.")
            }
        }
        if (response.code in 300..399) {
            val location = response.header("Location")
            response.close()
            if (location.isNullOrBlank()) throw UpdateException("Przekierowanie bez adresu (HTTP ${response.code})")
            val next = URI(current).resolve(location)
            if (!next.scheme.equals("https", true) && URI(current).scheme.equals("https", true)) {
                throw UpdateException("Odrzucono przekierowanie z HTTPS na niezabezpieczony adres")
            }
            current = next.toString()
        } else {
            return response
        }
    }
    throw UpdateException("Zbyt wiele przekierowań")
}

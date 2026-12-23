package io.github.jrayala_livecode.p2plibrary.server

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** A validated server base address, always ending in "/". */
data class ServerUrl(val base: String) {

    /** Image and stream URLs from the server may be server-relative or absolute. */
    fun resolve(url: String?): String? = when {
        url.isNullOrBlank() -> null
        url.startsWith("http://") || url.startsWith("https://") -> url
        else -> base + url.removePrefix("/")
    }

    /** Plain HTTP to something that does not look like a home network or VPN address. */
    val isPublicCleartext: Boolean
        get() {
            val url = base.toHttpUrlOrNull() ?: return false
            return !url.isHttps && !isPrivateHost(url.host)
        }

    companion object {
        /** Accepts "host:port" or a full URL; returns null when it cannot be an address. */
        fun parse(input: String): ServerUrl? {
            val text = input.trim()
            if (text.isEmpty() || text.any { it.isWhitespace() }) return null
            val withScheme = if ("://" in text) text else "http://$text"
            val url = withScheme.toHttpUrlOrNull() ?: return null
            if (url.username.isNotEmpty() || url.query != null || url.fragment != null) return null
            return ServerUrl(url.toString().trimEnd('/') + "/")
        }

        private val PRIVATE_SUFFIXES = listOf(".local", ".lan", ".home.arpa", ".internal", ".ts.net")
        private val IPV4 = Regex("""(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})""")

        private fun isPrivateHost(host: String): Boolean {
            IPV4.matchEntire(host)?.let { match ->
                val (a, b) = match.destructured.toList().map(String::toInt)
                return a == 10 || a == 127 || (a == 192 && b == 168) || (a == 169 && b == 254) ||
                    (a == 172 && b in 16..31) || (a == 100 && b in 64..127)
            }
            if (':' in host) return host == "::1" || host.startsWith("f")
            return '.' !in host || PRIVATE_SUFFIXES.any(host::endsWith)
        }
    }
}

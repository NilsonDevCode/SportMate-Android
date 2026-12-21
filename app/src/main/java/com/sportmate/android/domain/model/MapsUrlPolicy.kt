package com.sportmate.android.domain.model

import java.net.URI
import java.net.URISyntaxException

private const val MAX_URL_LENGTH = 2048
private const val HTTPS = "https"
private val MAP_HOSTS = setOf("www.google.com", "maps.google.com", "google.com", "maps.app.goo.gl", "goo.gl")

object MapsUrlPolicy {
    fun isValid(value: String): Boolean {
        if (value.isBlank() || value.length > MAX_URL_LENGTH) return false
        return try {
            val uri = URI(value)
            uri.scheme == HTTPS && uri.host in MAP_HOSTS && uri.userInfo == null
        } catch (_: URISyntaxException) {
            false
        }
    }
}

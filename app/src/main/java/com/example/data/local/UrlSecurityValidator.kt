package com.example.data.local

import com.example.data.model.SocialPlatform
import java.net.URI

/**
 * Security validator for external URLs and user-supplied social handles.
 * Prevents open redirects, insecure http:// links, and dangerous schemes (javascript:, file:, intent:, data:).
 */
object UrlSecurityValidator {

  private const val MAX_URL_LENGTH = 512
  private val SLUG_ALLOWED_REGEX = Regex("[^A-Za-z0-9._-]")

  private val ALLOWED_BASE_DOMAINS_BY_PLATFORM: Map<SocialPlatform, Set<String>> = mapOf(
    SocialPlatform.LINKEDIN to setOf("linkedin.com"),
    SocialPlatform.INSTAGRAM to setOf("instagram.com"),
    SocialPlatform.FACEBOOK to setOf("facebook.com", "fb.com"),
    SocialPlatform.X_TWITTER to setOf("x.com", "twitter.com")
  )

  private val ALL_ALLOWED_EXTERNAL_BASE_DOMAINS: Set<String> =
    ALLOWED_BASE_DOMAINS_BY_PLATFORM.values.flatten().toSet() + setOf("msattorney.game")

  private fun isHostWithinDomains(host: String, baseDomains: Set<String>): Boolean {
    val normalizedHost = host.lowercase().trimEnd('.')
    return baseDomains.any { base ->
      normalizedHost == base || normalizedHost.endsWith(".$base")
    }
  }

  /**
   * Builds and validates a safe HTTPS profile URL from either a username handle or an explicit URL.
   * Returns null if the input uses a disallowed scheme, untrusted domain, embedded userinfo, or control characters.
   */
  fun resolveSafeSocialProfileUrl(platform: SocialPlatform, rawHandleOrUrl: String): String? {
    val trimmed = PasswordHasher.sanitizeText(rawHandleOrUrl, 200)
    if (trimmed.isBlank() || trimmed.any { it.isWhitespace() }) return null

    // Reject dangerous schemes explicitly
    val lower = trimmed.lowercase()
    if (lower.startsWith("http://") ||
      lower.startsWith("javascript:") ||
      lower.startsWith("file:") ||
      lower.startsWith("content:") ||
      lower.startsWith("data:") ||
      lower.startsWith("intent:")
    ) {
      return null
    }

    val allowedDomains = ALLOWED_BASE_DOMAINS_BY_PLATFORM[platform].orEmpty()
    val firstSegment = lower.substringBefore('/')
    val looksLikeBareDomain = !lower.contains("://") &&
      trimmed.contains('/') &&
      isHostWithinDomains(firstSegment, allowedDomains)

    val candidateUrl = when {
      lower.startsWith("https://") -> trimmed
      lower.contains("://") -> return null
      looksLikeBareDomain -> "https://$trimmed"
      else -> {
        val slug = sanitizeHandleSlug(trimmed) ?: return null
        when (platform) {
          SocialPlatform.LINKEDIN -> "https://www.linkedin.com/in/$slug"
          SocialPlatform.INSTAGRAM -> "https://www.instagram.com/$slug"
          SocialPlatform.FACEBOOK -> "https://www.facebook.com/$slug"
          SocialPlatform.X_TWITTER -> "https://x.com/$slug"
        }
      }
    }

    return validateHttpsUrl(candidateUrl, allowedDomains)
  }

  private val OFFICIAL_SOURCE_BASE_DOMAINS: Set<String> = setOf(
    "indiacode.nic.in",
    "egazette.gov.in",
    "sci.gov.in",
    "legislative.gov.in",
    "meity.gov.in",
    "prsindia.org",
    "indiankanoon.org"
  )

  /**
   * Validates any external HTTPS URL against official Indian legal source domains.
   * Rejects non-https schemes, embedded userinfo, whitespace, and non-allow-listed hosts.
   */
  fun validateOfficialSourceUrl(rawUrl: String): String? {
    return validateHttpsUrl(rawUrl, OFFICIAL_SOURCE_BASE_DOMAINS)
  }

  private val HELPLINE_SITE_BASE_DOMAINS: Set<String> = setOf(
    "112.gov.in",
    "mha.gov.in",
    "cybercrime.gov.in",
    "myscheme.gov.in",
    "ncw.gov.in",
    "childlineindia.org",
    "ncbmanas.gov.in",
    "socialjustice.gov.in",
    "nalsa.gov.in",
    "consumerhelpline.gov.in",
    "mohfw.gov.in",
    "dosje.gov.in",
    "pib.gov.in"
  )

  /**
   * Validates any external HTTPS URL against verified official Indian helpline & source domains.
   * Rejects non-https schemes, embedded userinfo, whitespace, over-long URLs, and untrusted hosts.
   */
  fun validateHelplineSiteUrl(rawUrl: String): String? {
    return validateHttpsUrl(rawUrl, HELPLINE_SITE_BASE_DOMAINS)
  }

  /**
   * Validates any external HTTPS URL against allowed domains (including subdomains) and safe URI syntax.
   */
  fun validateHttpsUrl(
    rawUrl: String,
    allowedBaseDomains: Set<String> = ALL_ALLOWED_EXTERNAL_BASE_DOMAINS
  ): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.length > MAX_URL_LENGTH || trimmed.any { it.isWhitespace() }) {
      return null
    }
    return try {
      val uri = URI(trimmed)
      val scheme = uri.scheme?.lowercase() ?: return null
      if (scheme != "https") return null
      if (!uri.rawUserInfo.isNullOrEmpty()) return null
      val host = uri.host?.lowercase() ?: return null
      if (!isHostWithinDomains(host, allowedBaseDomains)) return null
      trimmed
    } catch (_: Exception) {
      null
    }
  }

  fun isValidHttpsUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.length > MAX_URL_LENGTH || trimmed.any { it.isWhitespace() }) {
      return false
    }
    return try {
      val uri = URI(trimmed)
      uri.scheme?.lowercase() == "https" &&
        uri.rawUserInfo.isNullOrEmpty() &&
        !uri.host.isNullOrBlank()
    } catch (_: Exception) {
      false
    }
  }

  fun sanitizeHandleSlug(rawHandle: String): String? {
    val cleaned = SLUG_ALLOWED_REGEX.replace(rawHandle.trim().removePrefix("@"), "").take(64)
    return cleaned.takeIf { it.isNotBlank() }
  }
}

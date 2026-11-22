package merail.life.domain

object ServerConstants {
    const val ACCESS_TOKEN = "X-Mejourney-Token"

    const val HTTP_SCHEME = "http"
    const val HTTPS_SCHEME = "https"
    const val SCHEME_SEPARATOR = "://"

    const val HTTP_URL_PREFIX = HTTP_SCHEME + SCHEME_SEPARATOR
    const val HTTPS_URL_PREFIX = HTTPS_SCHEME + SCHEME_SEPARATOR
}
package tv.porkmas.core.json

import kotlinx.serialization.json.Json

val PorkmasJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}
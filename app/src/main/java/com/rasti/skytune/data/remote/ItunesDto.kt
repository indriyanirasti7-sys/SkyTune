package com.rasti.skytune.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AudiusResponse(
    @SerialName("data") val data: List<AudiusTrackDto>? = null
)

@Serializable
data class AudiusTrackDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("user") val user: AudiusUserDto? = null,
    @SerialName("artwork") val artwork: AudiusArtworkDto? = null,
    @SerialName("stream") val stream: AudiusStreamDto? = null
)

@Serializable
data class AudiusUserDto(
    @SerialName("name") val name: String
)

@Serializable
data class AudiusArtworkDto(
    @SerialName("480x480") val cover480: String? = null,
    @SerialName("150x150") val cover150: String? = null
)

@Serializable
data class AudiusStreamDto(
    @SerialName("url") val url: String? = null
)
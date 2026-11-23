package com.rasti.skytune.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ItunesResponse(
    @SerialName("resultCount") val resultCount: Int,
    @SerialName("results") val results: List<ItunesSongDto>
)

@Serializable
data class ItunesSongDto(
    @SerialName("trackId") val trackId: Long,
    @SerialName("trackName") val trackName: String? = null,
    @SerialName("artistName") val artistName: String? = null,
    @SerialName("collectionName") val collectionName: String? = null,
    @SerialName("artworkUrl100") val artworkUrl100: String? = null,
    @SerialName("previewUrl") val previewUrl: String? = null,
    @SerialName("trackViewUrl") val trackViewUrl: String? = null
)
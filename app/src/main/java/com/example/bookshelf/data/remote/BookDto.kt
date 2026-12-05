package com.example.bookshelf.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponse(
    val docs: List<BookDto> = emptyList()
)

@Serializable
data class BookDto(
    val key: String,                                   // e.g. "/works/OL82563W"
    val title: String = "Unknown title",
    @SerialName("author_name")
    val authorNames: List<String>? = null,
    @SerialName("cover_i")
    val coverId: Int? = null
)
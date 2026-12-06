package com.example.bookshelf.data.remote

import com.example.bookshelf.data.model.Book
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookSearchResponse(
    val docs: List<BookDto> = emptyList()
)

@Serializable
data class BookDto(
    val key: String = "",
    val title: String = "Unknown Title",

    @SerialName("author_name")
    val authorNames: List<String>? = null,

    @SerialName("cover_i")
    val coverId: Int? = null
) {
    fun toBook(): Book {
        return Book(
            id = key,
            title = title,
            author = authorNames
                ?.joinToString(", ")
                ?.ifBlank { "Unknown Author" }
                ?: "Unknown Author",
            coverUrl = coverId?.let {
                "https://covers.openlibrary.org/b/id/$it-M.jpg?default=false"
            }
        )
    }
}
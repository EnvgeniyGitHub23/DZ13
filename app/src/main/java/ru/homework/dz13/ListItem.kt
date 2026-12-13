package ru.homework.dz13

/** Модель элементов списка. Три типа: пост с картинкой, текстовая заметка, заголовок секции. */
sealed class ListItem {

    data class ImagePost(
        val title: String,
        val body: String,
        val isLiked: Boolean = false
    ) : ListItem()

    data class TextNote(
        val title: String,
        val body: String,
        val isStarred: Boolean = false
    ) : ListItem()

    data class Header(val title: String) : ListItem()
}

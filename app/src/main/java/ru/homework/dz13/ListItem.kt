package ru.homework.dz13

/** Модель элементов списка. Три типа: пост с картинкой, текстовая заметка, заголовок секции. */
sealed class ListItem {

    // Общий заголовок для всех типов элемнтов
    abstract val title: String

    data class ImagePost(
        override val title: String,
        val body: String,
        val isLiked: Boolean = false
    ) : ListItem()

    data class TextNote(
        override val title: String,
        val body: String,
        val isStarred: Boolean = false
    ) : ListItem()

    data class Header(override val title: String) : ListItem()
}

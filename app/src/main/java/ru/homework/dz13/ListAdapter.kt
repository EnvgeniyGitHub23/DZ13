package ru.homework.dz13

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.homework.dz13.databinding.ItemHeaderBinding
import ru.homework.dz13.databinding.ItemImageCardBinding
import ru.homework.dz13.databinding.ItemTextCardBinding

class ListAdapter(
    private val items: MutableList<ListItem>,
    private val onItemClick: (ListItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_IMAGE = 0
        const val TYPE_TEXT = 1
        const val TYPE_HEADER = 2
    }

    class ImageCardHolder(val binding: ItemImageCardBinding) : RecyclerView.ViewHolder(binding.card) {
        fun bind(
            item: ListItem.ImagePost,
            onLikeClick: (Int) -> Unit,
            onMoveUp: (Int) -> Unit,
            onMoveDown: (Int) -> Unit,
            onItemClick: (ListItem) -> Unit
        ) {
            binding.title.text = item.title
            binding.body.text = item.body
            binding.btnLike.setImageResource(
                if (item.isLiked) R.drawable.ic_heart_filled else R.drawable.ic_heart_outlined
            )
            binding.btnLike.setOnClickListener { onLikeClick(absoluteAdapterPosition) }
            binding.btnMoveUp.setOnClickListener { onMoveUp(absoluteAdapterPosition) }
            binding.btnMoveDown.setOnClickListener { onMoveDown(absoluteAdapterPosition) }
            binding.card.setOnClickListener { onItemClick(item) }
        }
    }

    class TextNoteHolder(val binding: ItemTextCardBinding) : RecyclerView.ViewHolder(binding.card) {
        fun bind(
            item: ListItem.TextNote,
            onStarClick: (Int) -> Unit,
            onMoveUp: (Int) -> Unit,
            onMoveDown: (Int) -> Unit,
            onItemClick: (ListItem) -> Unit
        ) {
            binding.title.text = item.title
            binding.body.text = item.body
            binding.btnStar.setImageResource(
                if (item.isStarred) R.drawable.ic_star_filled else R.drawable.ic_star_outlined
            )
            binding.btnStar.setOnClickListener { onStarClick(absoluteAdapterPosition) }
            binding.btnMoveUp.setOnClickListener { onMoveUp(absoluteAdapterPosition) }
            binding.btnMoveDown.setOnClickListener { onMoveDown(absoluteAdapterPosition) }
            binding.card.setOnClickListener { onItemClick(item) }
        }
    }

    class HeaderHolder(val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.headerTitle) {
        fun bind(item: ListItem.Header, onItemClick: (ListItem) -> Unit) {
            binding.headerTitle.text = item.title
            binding.headerTitle.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is ListItem.ImagePost -> TYPE_IMAGE
        is ListItem.TextNote -> TYPE_TEXT
        is ListItem.Header -> TYPE_HEADER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_IMAGE -> ImageCardHolder(ItemImageCardBinding.inflate(inflater, parent, false))
            TYPE_TEXT -> TextNoteHolder(ItemTextCardBinding.inflate(inflater, parent, false))
            else -> HeaderHolder(ItemHeaderBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ListItem.ImagePost -> (holder as ImageCardHolder).bind(
                item, ::onLikeClick, ::onMoveUp, ::onMoveDown, onItemClick
            )
            is ListItem.TextNote -> (holder as TextNoteHolder).bind(
                item, ::onStarClick, ::onMoveUp, ::onMoveDown, onItemClick
            )
            is ListItem.Header -> (holder as HeaderHolder).bind(item, onItemClick)
        }
    }

    override fun getItemCount(): Int = items.size

    /** Клик по сердечку: меняем лайк у поста и перерисовываем элемент. */
    private fun onLikeClick(position: Int) {
        val item = items[position]
        if (item is ListItem.ImagePost) {
            items[position] = item.copy(isLiked = !item.isLiked)
            notifyItemChanged(position)
        }
    }

    /** Клик по звёздочке: меняем «избранное» у заметки. */
    private fun onStarClick(position: Int) {
        val item = items[position]
        if (item is ListItem.TextNote) {
            items[position] = item.copy(isStarred = !item.isStarred)
            notifyItemChanged(position)
        }
    }

    /** Кнопка «вверх» на карточке. */
    private fun onMoveUp(position: Int) {
        if (position > 0) moveItem(position, position - 1)
    }

    /** Кнопка «вниз» на карточке. */
    private fun onMoveDown(position: Int) {
        if (position < items.size - 1) moveItem(position, position + 1)
    }

    // Переместить элемент
    fun moveItem(from: Int, to: Int) {
        if (from !in items.indices || to !in items.indices) return
        val item = items.removeAt(from)
        items.add(to, item)
        notifyItemMoved(from, to)
    }

    /** Удалить элемент (свайп ItemTouchHelper). */
    fun removeItem(position: Int) {
        if (position !in items.indices) return
        items.removeAt(position)
        notifyItemRemoved(position)
    }

    /** FAB: добавляем элемент в конец списка. */
    fun addItem(item: ListItem) {
        items.add(item)
        notifyItemInserted(items.size - 1)
    }
}

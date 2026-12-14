package ru.homework.dz13

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.homework.dz13.databinding.ItemHeaderBinding
import ru.homework.dz13.databinding.ItemImageCardBinding
import ru.homework.dz13.databinding.ItemTextCardBinding

//только рисует список и передаёт клики во вне
class ListAdapter(
    private val items: MutableList<ListItem>,
    private val onLikeClick: (Int) -> Unit,
    private val onStarClick: (Int) -> Unit,
    private val onMoveUp: (Int) -> Unit,
    private val onMoveDown: (Int) -> Unit,
    private val onItemClick: (ListItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_IMAGE = 0
        const val TYPE_TEXT = 1
        const val TYPE_HEADER = 2
    }

    // Обновить данные списка ,вызывается из наблюдателя LiveData
    fun updateData(newItems: List<ListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class ImageCardHolder(val binding: ItemImageCardBinding) : RecyclerView.ViewHolder(binding.card) {
        fun bind(item: ListItem.ImagePost) {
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

    inner class TextNoteHolder(val binding: ItemTextCardBinding) : RecyclerView.ViewHolder(binding.card) {
        fun bind(item: ListItem.TextNote) {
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

    inner class HeaderHolder(val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.headerTitle) {
        fun bind(item: ListItem.Header) {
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
            is ListItem.ImagePost -> (holder as ImageCardHolder).bind(item)
            is ListItem.TextNote -> (holder as TextNoteHolder).bind(item)
            is ListItem.Header -> (holder as HeaderHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size
}

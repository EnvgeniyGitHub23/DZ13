package ru.homework.dz13

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import ru.homework.dz13.databinding.FragmentPostsBinding

class PostsFragment : Fragment() {

    private var _binding: FragmentPostsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ListAdapter

    private val items = mutableListOf<ListItem>()
    private var counter = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ListAdapter(items)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        seedInitialData()

        binding.fabAdd.setOnClickListener {
            // FAB добавляет новый элемент, чередуя два типа карточек
            val newItem = if (counter % 2 == 1) {
                ListItem.ImagePost(
                    title = "Новый пост №$counter",
                    body = "Пост, добавленный по нажатию FAB"
                )
            } else {
                ListItem.TextNote(
                    title = "Новая заметка №$counter",
                    body = "Заметка, добавленная по нажатию FAB"
                )
            }
            counter++
            adapter.addItem(newItem)
            binding.recyclerView.smoothScrollToPosition(items.size - 1)
        }
    }

    private fun seedInitialData() {
        items.add(ListItem.Header(title = "Посты с картинками"))
        items.add(ListItem.ImagePost(title = "Первый пост", body = "Пост с картинкой и лайком"))
        items.add(ListItem.ImagePost(title = "Второй пост", body = "Ещё один пост", isLiked = true))
        items.add(ListItem.Header(title = "Текстовые заметки"))
        items.add(ListItem.TextNote(title = "Заметка", body = "Короткий текст заметки", isStarred = true))
        items.add(ListItem.TextNote(title = "Вторая заметка", body = "Текст второй заметки"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

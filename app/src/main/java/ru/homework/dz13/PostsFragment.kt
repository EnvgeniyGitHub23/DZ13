package ru.homework.dz13

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

        // Клик по элементу  показываем его заголовок в toast
        adapter = ListAdapter(items) { item ->
            Toast.makeText(requireContext(), item.title, Toast.LENGTH_SHORT).show()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        seedInitialData()

        // ItemTouchHelper drag вверх/вниз для перемещения, свайп  удаление
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.START or ItemTouchHelper.END
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                adapter.moveItem(
                    viewHolder.bindingAdapterPosition,
                    target.bindingAdapterPosition
                )
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                adapter.removeItem(viewHolder.bindingAdapterPosition)
            }
        }
        ItemTouchHelper(simpleCallback).attachToRecyclerView(binding.recyclerView)

        // FAB: добавление нового элемента
        binding.fabAdd.setOnClickListener {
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

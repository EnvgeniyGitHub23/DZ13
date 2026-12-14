package ru.homework.dz13

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.homework.dz13.databinding.FragmentPostsBinding

class PostsFragment : Fragment() {

    private var _binding: FragmentPostsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PostViewModel by viewModels()
    private lateinit var adapter: ListAdapter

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

        // Адаптер
        adapter = ListAdapter(
            mutableListOf(),
            onLikeClick = viewModel::toggleLike,
            onStarClick = viewModel::toggleStar,
            onMoveUp = viewModel::moveUp,
            onMoveDown = viewModel::moveDown,
            onItemClick = { item ->
                Toast.makeText(requireContext(), item.title, Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Наблюдаем за списком во вьюмодел и обновляем адаптер
        viewModel.items.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }

        // ItemTouchHelper: drag вверх/вниз  перемещение, свайп — удаление
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.START or ItemTouchHelper.END
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                viewModel.moveItem(
                    viewHolder.bindingAdapterPosition,
                    target.bindingAdapterPosition
                )
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                viewModel.removeItem(viewHolder.bindingAdapterPosition)
            }
        }
        ItemTouchHelper(simpleCallback).attachToRecyclerView(binding.recyclerView)

        // FAB: добавление нового элемента через ViewModel
        binding.fabAdd.setOnClickListener {
            viewModel.addFabItem()
            binding.recyclerView.smoothScrollToPosition(adapter.itemCount - 1)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

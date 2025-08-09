package com.example.androidexam.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidexam.databinding.FragmentListBinding
import com.example.androidexam.util.Resource

class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ListViewModel by viewModels()
    private lateinit var adapter: ItemsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
        
        // Setup swipe to refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadItems()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = ItemsAdapter(
            onItemClick = { item ->
                // Navigate to detail fragment
                val action = ListFragmentDirections.actionListFragmentToDetailFragment(item.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { item ->
                // Toggle favorite status
                viewModel.toggleFavorite(item)
            }
        )
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ListFragment.adapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.itemsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.tvError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.tvError.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    
                    result.data?.let { items ->
                        adapter.submitList(items)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    
                    // Show error only if we don't have any data
                    if (adapter.currentList.isEmpty()) {
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = result.message
                    } else {
                        // Otherwise just show a toast
                        Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

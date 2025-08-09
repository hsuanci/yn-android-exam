package com.example.androidexam.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.androidexam.R
import com.example.androidexam.databinding.FragmentDetailBinding
import com.example.androidexam.util.Resource

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: DetailViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        observeViewModel()
        
        // Load item details
        viewModel.loadItemDetail(args.itemId)
        
        // Setup favorite button
        binding.btnFavorite.setOnClickListener {
            val currentItem = viewModel.itemDetailState.value?.data
            if (currentItem != null) {
                viewModel.toggleFavorite(currentItem.id, currentItem.isFavorite)
            }
        }
    }
    
    private fun observeViewModel() {
        viewModel.itemDetailState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.detailContent.visibility = View.GONE
                    binding.tvError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.detailContent.visibility = View.VISIBLE
                    binding.tvError.visibility = View.GONE
                    
                    result.data?.let { item ->
                        binding.tvTitle.text = item.title
                        binding.tvDescription.text = item.title // Use title as description
                        
                        // Load image
                        Glide.with(this)
                            .load(item.imageUrl)
                            .centerCrop()
                            .placeholder(R.drawable.ic_placeholder)
                            .error(R.drawable.ic_error)
                            .into(binding.ivImage)
                        
                        // Set favorite icon
                        val favoriteIcon = if (item.isFavorite) {
                            R.drawable.ic_favorite
                        } else {
                            R.drawable.ic_favorite_border
                        }
                        binding.btnFavorite.setImageResource(favoriteIcon)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.detailContent.visibility = View.GONE
                    binding.tvError.visibility = View.VISIBLE
                    binding.tvError.text = result.message
                    
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

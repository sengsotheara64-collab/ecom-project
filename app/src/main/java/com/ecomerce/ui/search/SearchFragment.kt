package com.ecomerce.ui.search

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.ecomerce.R
import com.ecomerce.data.dto.ProductDto
import com.ecomerce.ui.adapter.ProductAdapter
import com.ecomerce.ui.favorites.FavoritesViewModel
import com.ecomerce.ui.newest.NewestViewModel
import com.ecomerce.databinding.FragmentSearchBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var productAdapter: ProductAdapter
    private val newestViewModel: NewestViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        observer()
        return binding.root
    }

    @SuppressLint("RestrictedApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.searchRv.apply {
            setHasFixedSize(true)
            layoutManager =
                StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        }

        binding.searchView.isIconified = false
        binding.searchView.requestFocus()
        observer()

        val searchEditText = binding.searchView.findViewById<SearchView.SearchAutoComplete>(
            androidx.appcompat.R.id.search_src_text
        )
        searchEditText.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        searchEditText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.gray))

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    searchViewModel.searchProduct(it)
                }
                return true
            }
        })


    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observer() {

        searchViewModel.searchList.observe(viewLifecycleOwner) {

            if (it.isNullOrEmpty()) {
                binding.cvSearchNotFound.visibility = View.VISIBLE
                binding.searchRv.visibility = View.GONE
            } else {

                binding.cvSearchNotFound.visibility = View.GONE
                binding.searchRv.visibility = View.VISIBLE

                productAdapter =
                    ProductAdapter(
                        it as MutableList<ProductDto>,
                        requireContext(),
                        layoutInflater,
                        favoritesViewModel
                    )

                binding.searchRv.adapter = productAdapter
            }
        }

        newestViewModel.newestList.observe(viewLifecycleOwner) { list ->

            productAdapter =
                ProductAdapter(
                    list as MutableList<ProductDto>,
                    requireContext(),
                    layoutInflater,
                    favoritesViewModel
                )

            binding.searchRv.adapter = productAdapter
        }
    }
}
package com.ecomerce.ui.electronic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.ecomerce.data.dto.ProductDto
import com.ecomerce.ui.adapter.ProductAdapter
import com.ecomerce.ui.favorites.FavoritesViewModel
import com.ecomerce.databinding.FragmentElectronicBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ElectronicFragment : Fragment() {

    private lateinit var rv: RecyclerView
    private lateinit var adapter: ProductAdapter
    private var _binding: FragmentElectronicBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ElectronicViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentElectronicBinding.inflate(inflater, container, false)
        observer()
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observer() {
        viewModel.electronicList.observe(viewLifecycleOwner) {
            adapter = ProductAdapter(
                it as MutableList<ProductDto>,
                requireContext(),
                layoutInflater,
                favoritesViewModel
            )
            rv = binding.electronicRv
            rv.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            rv.adapter = adapter
        }
    }
}
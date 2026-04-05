package com.ecomerce.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.denzcoskun.imageslider.models.SlideModel
import com.ecomerce.ui.adapter.BrandAdapter
import com.ecomerce.ui.home.viewpager.ViewPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.ecomerce.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var rv: RecyclerView
    private lateinit var adapter: BrandAdapter
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(this){
            requireActivity().finish()
        }

        observer()

        binding.productViewPager.adapter = ViewPagerAdapter(parentFragmentManager, lifecycle)
        binding.productViewPager.offscreenPageLimit = 100

        homeViewModel.tabList.observe(viewLifecycleOwner) { tabs ->

            val tabNames = tabs.map { it.name }

            binding.productViewPager.adapter =
                ViewPagerAdapter(parentFragmentManager, lifecycle)

            TabLayoutMediator(
                binding.homeTabLayout,
                binding.productViewPager
            ) { tab, position ->

                tab.text = tabNames[position]

            }.attach()
        }

        bannerObserver()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observer() {
        homeViewModel.brandDtoList.observe(viewLifecycleOwner) {
            adapter = BrandAdapter(it)
            rv = binding.brandRecyclerView
            rv.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            rv.adapter = adapter
        }
    }

    private fun bannerObserver(){
        homeViewModel.bannerList.observe(viewLifecycleOwner) {

            val adList = ArrayList<SlideModel>()

            it.forEach { banner ->
                adList.add(SlideModel(banner.image))
            }

            binding.adImageSlider.setImageList(adList)
        }
    }
}
package com.ecomerce.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ecomerce.data.dto.BannerDto
import com.ecomerce.data.dto.BrandDto
import com.ecomerce.data.dto.TabDto
import com.ecomerce.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val ioDispatcher: CoroutineContext
) : ViewModel() {

    private var _brandDtoList = MutableLiveData<List<BrandDto>>()
    val brandDtoList: LiveData<List<BrandDto>>
        get() = _brandDtoList

    private var _bannerList = MutableLiveData<List<BannerDto>>()
    val bannerList: LiveData<List<BannerDto>>
        get() = _bannerList

    private var _tabList = MutableLiveData<List<TabDto>>()
    val tabList: LiveData<List<TabDto>>
        get() = _tabList

    init {

        getBrands()
        getBanners()
        getTabs()
    }

    private fun seedData() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.seedBrands()
            productRepository.seedTabs()
        }
    }
    private fun getBrands() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.getBrands(_brandDtoList)
        }
    }

    private fun getBanners() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.getHomeBanners(_bannerList)
        }
    }

    private fun getTabs() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.getHomeTabs(_tabList)
        }
    }

}
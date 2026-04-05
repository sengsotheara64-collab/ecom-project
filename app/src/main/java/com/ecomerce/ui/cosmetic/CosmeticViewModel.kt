package com.ecomerce.ui.cosmetic

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ecomerce.data.dto.ProductDto
import com.ecomerce.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@HiltViewModel
class CosmeticViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val ioDispatcher: CoroutineContext
) : ViewModel() {

    private val _cosmeticList = MutableLiveData<List<ProductDto>>()
    val cosmeticList: LiveData<List<ProductDto>>
        get() = _cosmeticList

    init {
        getCosmeticProducts()
    }

    private fun getCosmeticProducts() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.getCosmetic(_cosmeticList)
        }
    }
}
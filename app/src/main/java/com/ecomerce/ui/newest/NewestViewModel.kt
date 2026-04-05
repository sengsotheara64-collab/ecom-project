package com.ecomerce.ui.newest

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
class NewestViewModel @Inject constructor(
    private val ioDispatcher: CoroutineContext,
    private val productRepository: ProductRepository
) : ViewModel() {

    private var _newestList = MutableLiveData<List<ProductDto>>()
    val newestList: LiveData<List<ProductDto>>
        get() = _newestList

    init {
        getNewest()
    }

    private fun getNewest() {
        CoroutineScope(ioDispatcher).launch {
            productRepository.getNewest(_newestList)
        }
    }
}
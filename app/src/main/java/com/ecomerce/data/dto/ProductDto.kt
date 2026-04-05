package com.ecomerce.data.dto

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProductDto(

    var id: String = "",

    var productName: String = "",

    var price: Int = 0,

    var brand: String = "",

    var picUrl: String = "",

    var secondPicUrl: String = "",

    var thirdPicUrl: String = "",

    var description: String = "",

    var isFavorite: Boolean = false,

    var rate: Int = 0,

    var stock: Int = 0,

    var piece: Int = 1,

    var category: String = "",

) : Parcelable

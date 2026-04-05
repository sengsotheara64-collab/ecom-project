package com.ecomerce.data.dto

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BannerDto (
    var id: String = "",
    val image: String = ""
) : Parcelable
package com.ecomerce.data.dto

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TabDto(
    var id: String = "",
    val name: String = ""
): Parcelable
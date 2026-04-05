package com.ecomerce.data.dto

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

@Parcelize
data class BrandDto(

    var id: String = "",

    var name: String = "",

    var picUrl: String = ""

) : Parcelable
package com.ecomerce.domain.model.data

data class Address(
    val name: String = "",
    val city: String = "",
    val district: String = "",
    val street: String = "",
    val phone: String = "",
    val no: String = "",
    val isDefault: Boolean? = false ,
)
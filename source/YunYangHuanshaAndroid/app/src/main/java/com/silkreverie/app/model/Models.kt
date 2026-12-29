package com.silkreverie.app.model

import android.net.Uri

data class Product(
    val spu: String,
    val name: String,
    val price: Int,
    val category: String,
    val categoryName: String,
    val imageRes: Int? = null,
    val colors: List<String> = listOf("墨黑", "薯莨棕"),
    val sizes: List<String> = listOf("M", "L", "XL"),
    val desc: String,
    val isSample: Boolean = false
)

data class CartItem(
    val product: Product,
    val color: String,
    val size: String,
    val quantity: Int = 1,
    val checked: Boolean = true
) {
    val key: String get() = "${product.spu}-$color-$size"
}

data class Order(
    val orderNo: String,
    val itemCount: Int,
    val total: Int,
    val status: String,
    val createdAt: String
)

data class FittingRecord(
    val taskNo: String,
    val product: Product,
    val photo: Uri?,
    val status: String = "流程演示完成"
)

enum class RootTab(val label: String) {
    HOME("首页"), SHOP("商品"), FITTING("AI试衣"), CART("购物袋"), PROFILE("我的")
}

enum class AuthPage {
    LOGIN, REGISTER
}

sealed interface Route {
    data object Root : Route
    data class Detail(val product: Product) : Route
    data object Checkout : Route
    data object Orders : Route
    data object Address : Route
    data object PickGoods : Route
    data object FittingResult : Route
    data object FittingRecords : Route
}

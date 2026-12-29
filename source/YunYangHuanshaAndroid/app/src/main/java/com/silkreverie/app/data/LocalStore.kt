package com.silkreverie.app.data

import android.content.Context
import android.net.Uri
import com.silkreverie.app.model.CartItem
import com.silkreverie.app.model.FittingRecord
import com.silkreverie.app.model.Order
import org.json.JSONArray
import org.json.JSONObject

/** 轻量本地仓库：保存购物流程数据，不保存密码或云端令牌。 */
class LocalStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "silk_demo_state",
        Context.MODE_PRIVATE
    )

    val recipient: String? get() = preferences.getString(KEY_RECIPIENT, null)
    val phone: String? get() = preferences.getString(KEY_PHONE, null)
    val address: String? get() = preferences.getString(KEY_ADDRESS, null)

    fun loadCart(): List<CartItem> = readArray(KEY_CART) { item ->
        val product = DemoData.products.firstOrNull { it.spu == item.optString("spu") } ?: return@readArray null
        val color = item.optString("color").ifEmpty { product.colors.first() }
        val size = item.optString("size").ifEmpty { product.sizes.first() }
        CartItem(
            product = product,
            color = if (color in product.colors) color else product.colors.first(),
            size = if (size in product.sizes) size else product.sizes.first(),
            quantity = item.optInt("quantity", 1).coerceIn(1, 99),
            checked = item.optBoolean("checked", true)
        )
    }

    fun loadOrders(): List<Order> = readArray(KEY_ORDERS) { item ->
        Order(
            orderNo = item.optString("orderNo"),
            itemCount = item.optInt("itemCount"),
            total = item.optInt("total"),
            status = item.optString("status"),
            createdAt = item.optString("createdAt")
        )
    }.filter { it.orderNo.isNotBlank() }

    fun loadFittingRecords(): List<FittingRecord> = readArray(KEY_FITTING) { item ->
        val product = DemoData.products.firstOrNull { it.spu == item.optString("spu") } ?: return@readArray null
        val taskNo = item.optString("taskNo")
        if (taskNo.isBlank()) return@readArray null
        val photo = item.optString("photo").takeIf { it.isNotBlank() }?.let(Uri::parse)
        FittingRecord(taskNo, product, photo, item.optString("status", "流程演示完成"))
    }

    fun loadSelectedFittingProduct() = preferences.getString(KEY_SELECTED_PRODUCT, null)
        ?.let { spu -> DemoData.products.firstOrNull { it.spu == spu } }

    fun save(
        cart: List<CartItem>,
        orders: List<Order>,
        fittingRecords: List<FittingRecord>,
        recipient: String,
        phone: String,
        address: String,
        selectedFittingProductSpu: String?
    ) {
        val cartJson = JSONArray().apply {
            cart.forEach { item ->
                put(JSONObject().apply {
                    put("spu", item.product.spu)
                    put("color", item.color)
                    put("size", item.size)
                    put("quantity", item.quantity)
                    put("checked", item.checked)
                })
            }
        }
        val orderJson = JSONArray().apply {
            orders.forEach { order ->
                put(JSONObject().apply {
                    put("orderNo", order.orderNo)
                    put("itemCount", order.itemCount)
                    put("total", order.total)
                    put("status", order.status)
                    put("createdAt", order.createdAt)
                })
            }
        }
        val fittingJson = JSONArray().apply {
            fittingRecords.forEach { record ->
                put(JSONObject().apply {
                    put("taskNo", record.taskNo)
                    put("spu", record.product.spu)
                    put("photo", record.photo?.toString().orEmpty())
                    put("status", record.status)
                })
            }
        }
        preferences.edit()
            .putString(KEY_CART, cartJson.toString())
            .putString(KEY_ORDERS, orderJson.toString())
            .putString(KEY_FITTING, fittingJson.toString())
            .putString(KEY_RECIPIENT, recipient)
            .putString(KEY_PHONE, phone)
            .putString(KEY_ADDRESS, address)
            .putString(KEY_SELECTED_PRODUCT, selectedFittingProductSpu)
            .apply()
    }

    private fun <T> readArray(key: String, transform: (JSONObject) -> T?): List<T> = try {
        val array = JSONArray(preferences.getString(key, "[]").orEmpty())
        buildList {
            for (index in 0 until array.length()) {
                transform(array.getJSONObject(index))?.let(::add)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private companion object {
        const val KEY_CART = "cart"
        const val KEY_ORDERS = "orders"
        const val KEY_FITTING = "fitting_records"
        const val KEY_RECIPIENT = "recipient"
        const val KEY_PHONE = "phone"
        const val KEY_ADDRESS = "address"
        const val KEY_SELECTED_PRODUCT = "selected_fitting_product"
    }
}

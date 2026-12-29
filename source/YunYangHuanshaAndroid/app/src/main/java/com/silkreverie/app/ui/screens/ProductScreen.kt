package com.silkreverie.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.silkreverie.app.data.DemoData
import com.silkreverie.app.model.Product
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.EmptyState
import com.silkreverie.app.ui.components.ProductListRow
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.components.SkuSheet
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.Paper

@Composable
fun ProductScreen(viewModel: AppViewModel) {
    var keyword by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ALL") }
    var skuProduct by remember { mutableStateOf<Product?>(null) }
    val products = DemoData.products.filter {
        (category == "ALL" || it.category == category) &&
            (keyword.isBlank() || it.name.contains(keyword, true) || it.spu.contains(keyword, true))
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            SectionHeader("Collection", "商品", Modifier.padding(top = 22.dp))
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, "搜索", tint = InkMute)
                TextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("搜索商品名称 / 编号") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Ink, unfocusedIndicatorColor = Hairline)
                )
                if (keyword.isNotEmpty()) IconButton({ keyword = "" }) { Icon(Icons.Outlined.Close, "清空") }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 10.dp)) {
                DemoData.categories.forEach { (name, code) ->
                    val selected = category == code
                    Text(
                        name,
                        Modifier.clickable { category = code }.padding(horizontal = 14.dp, vertical = 12.dp),
                        color = if (selected) Ink else InkMute,
                        style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            Text(
                "点击商品进入详情选规格；点击商品右侧 + 可直接选规格并加入购物袋",
                Modifier.padding(top = 10.dp),
                color = InkMute,
                style = MaterialTheme.typography.bodySmall
            )
            if (products.isEmpty()) {
                EmptyState("未找到相关商品", "清空筛选") { keyword = ""; category = "ALL" }
            } else {
                LazyColumn { items(products, key = { it.spu }) { product ->
                    ProductListRow(product, { viewModel.openProduct(product) }, { skuProduct = product })
                } }
            }
        }
        SkuSheet(skuProduct, { skuProduct = null }) { color, size, qty ->
            skuProduct?.let { viewModel.addToCart(it, color, size, qty) }
            skuProduct = null
        }
    }
}

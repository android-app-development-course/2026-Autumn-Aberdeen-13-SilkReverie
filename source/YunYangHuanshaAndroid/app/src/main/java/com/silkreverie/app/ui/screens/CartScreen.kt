package com.silkreverie.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.EmptyState
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.ProductImage
import com.silkreverie.app.ui.components.QuantitySelector
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.theme.Cream
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.Paper

@Composable
fun CartScreen(viewModel: AppViewModel) {
    val checked = viewModel.cart.filter { it.checked }
    val total = checked.sumOf { it.product.price * it.quantity }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            SectionHeader("Shopping Bag", "购物袋", Modifier.padding(top = 22.dp))
            if (viewModel.cart.isEmpty()) {
                EmptyState("购物袋还是空的", "去逛逛 →") { viewModel.selectTab(RootTab.SHOP) }
            } else {
                LazyColumn(Modifier.padding(bottom = 88.dp)) {
                    items(viewModel.cart, key = { it.key }) { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(24.dp).border(1.dp, if (item.checked) Ink else InkMute)
                                    .background(if (item.checked) Ink else Paper).clickable { viewModel.toggleCartItem(item.key) },
                                contentAlignment = Alignment.Center
                            ) { if (item.checked) Icon(Icons.Outlined.Check, "已选择", tint = Cream, modifier = Modifier.size(17.dp)) }
                            ProductImage(item.product, Modifier.padding(start = 12.dp).size(88.dp, 108.dp))
                            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                                Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.color} / ${item.size}", Modifier.padding(top = 5.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                                Text("¥ ${item.product.price}", Modifier.padding(top = 8.dp), fontFamily = FontFamily.Serif, fontSize = 20.sp)
                                QuantitySelector(item.quantity, { viewModel.changeQuantity(item.key, -1) }, { viewModel.changeQuantity(item.key, 1) })
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                    }
                }
            }
        }
        if (viewModel.cart.isNotEmpty()) {
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Paper).padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (viewModel.cart.all { it.checked }) "全选 ✓" else "全选", Modifier.clickable { viewModel.toggleAll() }, style = MaterialTheme.typography.bodySmall)
                Text("删除", Modifier.padding(start = 12.dp).clickable { viewModel.removeChecked() }, color = InkMute, style = MaterialTheme.typography.bodySmall)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text("合计", color = InkMute, style = MaterialTheme.typography.labelSmall)
                    Text("¥ $total", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                }
                InkButton("结算（${checked.sumOf { it.quantity }}）", { if (checked.isNotEmpty()) viewModel.navigate(Route.Checkout) }, Modifier.height(48.dp), enabled = checked.isNotEmpty())
            }
        }
    }
}

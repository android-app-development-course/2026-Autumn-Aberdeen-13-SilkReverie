package com.silkreverie.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.EmptyState
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.ProductImage
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.components.TopBar
import com.silkreverie.app.ui.theme.Cinnabar
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.InkSoft
import com.silkreverie.app.ui.theme.Paper

@Composable
fun CheckoutScreen(viewModel: AppViewModel) {
    val selected = viewModel.cart.filter { it.checked }
    val total = selected.sumOf { it.product.price * it.quantity }
    Column(Modifier.fillMaxSize()) {
        TopBar("确认订单", viewModel::back, "CHECKOUT")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Row(Modifier.fillMaxWidth().clickable { viewModel.navigate(Route.Address) }.padding(vertical = 20.dp)) {
                Icon(Icons.Outlined.LocationOn, "收货地址", tint = Cinnabar)
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text("${viewModel.recipient}  ${viewModel.phone}", style = MaterialTheme.typography.titleMedium)
                    Text(viewModel.address, Modifier.padding(top = 5.dp), color = InkSoft, style = MaterialTheme.typography.bodySmall)
                }
                Text("›", color = InkMute, fontSize = 24.sp)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            selected.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    ProductImage(item.product, Modifier.height(88.dp).fillMaxWidth(.23f))
                    Column(Modifier.padding(start = 14.dp).weight(1f)) {
                        Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                        Text("${item.color} / ${item.size}  × ${item.quantity}", Modifier.padding(top = 5.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("¥ ${item.product.price * item.quantity}", fontFamily = FontFamily.Serif)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                Text("商品合计", Modifier.weight(1f), color = InkMute)
                Text("¥ $total", fontFamily = FontFamily.Serif, fontSize = 24.sp)
            }
            Text("说明：提交后生成并保存本地演示订单，不调用真实支付。", color = InkMute, style = MaterialTheme.typography.bodySmall)
        }
        InkButton("提交演示订单 · ¥ $total", viewModel::submitDemoOrder, Modifier.fillMaxWidth().padding(18.dp), enabled = selected.isNotEmpty())
    }
}

@Composable
fun OrdersScreen(viewModel: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        TopBar("我的订单", viewModel::back, "ORDER ARCHIVE")
        if (viewModel.orders.isEmpty()) EmptyState("暂无订单", "返回", viewModel::back)
        else LazyColumn(Modifier.padding(horizontal = 22.dp)) {
            items(viewModel.orders, key = { it.orderNo }) { order ->
                Column(Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                    Row {
                        Text(order.orderNo, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        Text(order.status, color = Cinnabar, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${order.createdAt} · 共 ${order.itemCount} 件", Modifier.padding(top = 8.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                    Text("¥ ${order.total}", Modifier.padding(top = 8.dp), fontFamily = FontFamily.Serif, fontSize = 25.sp)
                    Box(Modifier.fillMaxWidth().padding(top = 16.dp).height(1.dp).background(Hairline))
                }
            }
        }
    }
}

@Composable
fun AddressScreen(viewModel: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        TopBar("收货地址", viewModel::back, "ADDRESS")
        Column(Modifier.padding(22.dp).verticalScroll(rememberScrollState())) {
            Text("收货地址仅保存在本机，不会上传。", color = InkMute, style = MaterialTheme.typography.bodySmall)
            AddressField("收货人", viewModel.recipient) { viewModel.recipient = it }
            AddressField("联系电话", viewModel.phone) { viewModel.phone = it }
            AddressField("详细地址", viewModel.address) { viewModel.address = it }
            InkButton("保存地址", { viewModel.noticeAddressSaved(); viewModel.back() }, Modifier.fillMaxWidth().padding(top = 24.dp), enabled = viewModel.recipient.isNotBlank() && viewModel.phone.isNotBlank() && viewModel.address.isNotBlank())
        }
    }
}

@Composable
private fun AddressField(label: String, value: String, onChange: (String) -> Unit) {
    Text(label, Modifier.padding(top = 22.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
    TextField(
        value, onChange, Modifier.fillMaxWidth(), singleLine = true,
        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Ink, unfocusedIndicatorColor = Hairline)
    )
}

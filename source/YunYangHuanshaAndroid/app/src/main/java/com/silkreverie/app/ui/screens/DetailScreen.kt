package com.silkreverie.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.Product
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.ChoiceGroup
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.LineButton
import com.silkreverie.app.ui.components.ProductImage
import com.silkreverie.app.ui.components.QuantitySelector
import com.silkreverie.app.ui.components.TopBar
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.InkSoft

@Composable
fun DetailScreen(product: Product, viewModel: AppViewModel) {
    var color by remember(product.spu) { mutableStateOf(product.colors.first()) }
    var size by remember(product.spu) { mutableStateOf(product.sizes.first()) }
    var quantity by remember(product.spu) { mutableStateOf(1) }
    Column(Modifier.fillMaxSize()) {
        TopBar("商品详情", viewModel::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            ProductImage(product, Modifier.fillMaxWidth().height(390.dp))
            Column(Modifier.padding(22.dp)) {
                Text(product.name, style = MaterialTheme.typography.headlineMedium)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp)) {
                    Text("¥ ${product.price}", Modifier.weight(1f), fontFamily = FontFamily.Serif, fontSize = 28.sp)
                    Text(product.spu, color = InkMute, style = MaterialTheme.typography.bodySmall)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                ChoiceGroup("颜色", product.colors, color) { color = it }
                ChoiceGroup("尺码", product.sizes, size) { size = it }
                Row(Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
                    Text("数量", Modifier.weight(1f), color = InkMute)
                    QuantitySelector(quantity, { if (quantity > 1) quantity-- }, { if (quantity < 99) quantity++ })
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                Text("面料与工艺", Modifier.padding(top = 22.dp), style = MaterialTheme.typography.titleLarge)
                Text(product.desc, Modifier.padding(top = 10.dp), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                Text("薯莨染色 · 河泥覆面 · 岭南晒莨", Modifier.padding(top = 10.dp, bottom = 20.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                if (product.isSample) InkButton("AI 试穿这件 →", {
                    viewModel.selectedFittingProduct = product
                    viewModel.selectTab(RootTab.FITTING)
                }, Modifier.fillMaxWidth())
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            LineButton("购物袋", { viewModel.selectTab(RootTab.CART) }, Modifier.weight(.75f))
            Box(Modifier.padding(4.dp))
            LineButton("加入购物袋", { viewModel.addToCart(product, color, size, quantity) }, Modifier.weight(1.25f))
            Box(Modifier.padding(4.dp))
            InkButton("立即购买", {
                viewModel.addToCart(product, color, size, quantity)
                viewModel.selectTab(RootTab.CART)
            }, Modifier.weight(1f))
        }
    }
}

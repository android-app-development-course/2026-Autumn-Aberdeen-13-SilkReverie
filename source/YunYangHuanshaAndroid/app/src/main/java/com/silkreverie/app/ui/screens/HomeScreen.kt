package com.silkreverie.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.data.DemoData
import com.silkreverie.app.model.Product
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.ProductCard
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.components.SkuSheet
import com.silkreverie.app.ui.components.WovenBackground
import com.silkreverie.app.ui.theme.Cinnabar
import com.silkreverie.app.ui.theme.Cream
import com.silkreverie.app.ui.theme.InkDeep

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    var skuProduct by remember { mutableStateOf<Product?>(null) }
    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(2) }) { HomeHero { viewModel.selectTab(RootTab.FITTING) } }
            item(span = { GridItemSpan(2) }) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("新中式", "男装", "香云纱", "礼盒").forEach {
                        Text(it, Modifier.clickable { viewModel.selectTab(RootTab.SHOP) }, fontFamily = FontFamily.Serif, fontSize = 16.sp)
                    }
                }
            }
            item(span = { GridItemSpan(2) }) { SectionHeader("Menswear", "男装专区", Modifier.padding(horizontal = 22.dp)) }
            itemsIndexed(DemoData.products.take(8)) { index, product ->
                ProductCard(
                    product = product,
                    onClick = { viewModel.openProduct(product) },
                    onAdd = { skuProduct = product },
                    modifier = Modifier.padding(
                        start = if (index % 2 == 0) 22.dp else 0.dp,
                        end = if (index % 2 == 1) 22.dp else 0.dp,
                        top = if (index % 2 == 1) 36.dp else 0.dp,
                        bottom = 12.dp
                    )
                )
            }
            item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(20.dp)) }
        }
        SkuSheet(skuProduct, { skuProduct = null }) { color, size, qty ->
            skuProduct?.let { viewModel.addToCart(it, color, size, qty) }
            skuProduct = null
        }
    }
}

@Composable
private fun HomeHero(onFitting: () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    Box(Modifier.fillMaxWidth().height(330.dp).background(InkDeep)) {
        WovenBackground(true, Modifier.fillMaxSize())
        Text("香\n云\n纱", Modifier.align(Alignment.TopEnd).padding(top = 30.dp, end = 28.dp), color = Cream.copy(alpha = .13f), fontFamily = FontFamily.Serif, fontSize = 34.sp, lineHeight = 42.sp)
        AnimatedVisibility(entered, enter = fadeIn() + slideInVertically { it / 6 }) {
            Column(Modifier.padding(start = 24.dp, top = 66.dp)) {
                Text("GAMBIERED SILK · LINGNAN", color = Cream.copy(alpha = .56f), style = MaterialTheme.typography.labelSmall)
                Text("云漾焕纱", Modifier.padding(top = 16.dp), style = MaterialTheme.typography.displayLarge, color = Cream)
                Text("千年香云纱，一袭岭南风", Modifier.padding(top = 12.dp), color = Cream.copy(alpha = .65f), fontFamily = FontFamily.Serif, fontSize = 15.sp)
                Row(Modifier.padding(top = 30.dp).clickable(onClick = onFitting).background(Cream.copy(alpha = .06f)).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("AI 试衣", color = Cream, style = MaterialTheme.typography.labelLarge)
                    Text("  →", color = Cream, fontFamily = FontFamily.Serif)
                }
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(24.dp).size(38.dp).background(Cinnabar), contentAlignment = Alignment.Center) {
            Text("焕", color = Cream, fontFamily = FontFamily.Serif, fontSize = 20.sp)
        }
    }
}

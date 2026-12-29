package com.silkreverie.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.silkreverie.app.data.DemoData
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.EmptyState
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.LineButton
import com.silkreverie.app.ui.components.ProductImage
import com.silkreverie.app.ui.components.ProductListRow
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.components.TopBar
import com.silkreverie.app.ui.components.WovenBackground
import com.silkreverie.app.ui.theme.Cinnabar
import com.silkreverie.app.ui.theme.Cream
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkDeep
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.InkSoft
import com.silkreverie.app.ui.theme.Paper
import com.silkreverie.app.ui.theme.SoftPaper

@Composable
fun FittingScreen(viewModel: AppViewModel) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) { viewModel.fittingPhoto = uri; viewModel.fittingPhotoDemo = false }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(190.dp).background(InkDeep)) {
                WovenBackground(true, Modifier.fillMaxSize())
                Column(Modifier.padding(24.dp)) {
                    Spacer(Modifier.height(22.dp))
                    Text("AI FITTING ROOM", color = Cream.copy(alpha = .55f), style = MaterialTheme.typography.labelSmall)
                    Text("AI 试衣间", Modifier.padding(top = 12.dp), color = Cream, style = MaterialTheme.typography.headlineLarge)
                    Text("上传一张照片，看见身着香云纱的自己", Modifier.padding(top = 10.dp), color = Cream.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(Modifier.padding(22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("上传照片", "挑选服装", "生成效果").forEachIndexed { i, label ->
                        Column { Text("0${i + 1}", color = Cinnabar, style = MaterialTheme.typography.labelSmall); Text(label, Modifier.padding(top = 5.dp), style = MaterialTheme.typography.bodyMedium) }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier.fillMaxWidth().height(280.dp).background(SoftPaper).clickable {
                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, contentAlignment = Alignment.Center
                ) {
                    WovenBackground(false, Modifier.fillMaxSize())
                    when {
                        viewModel.fittingPhoto != null -> AsyncImage(viewModel.fittingPhoto, "已选择的试衣照片", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        viewModel.fittingPhotoDemo -> Icon(Icons.Outlined.Person, "演示人物照片", Modifier.size(150.dp), tint = Ink.copy(alpha = .18f))
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Add, "上传照片", Modifier.size(36.dp), tint = InkMute)
                            Text("上传正面全身照", Modifier.padding(top = 8.dp), color = InkMute)
                        }
                    }
                    Text("照片预览", Modifier.align(Alignment.TopStart).background(Paper).padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = InkMute)
                }
                LineButton("使用演示人物", { viewModel.fittingPhotoDemo = true; viewModel.fittingPhoto = null }, Modifier.fillMaxWidth().padding(top = 10.dp).height(44.dp))
                Text("试穿服装", Modifier.padding(top = 24.dp, bottom = 10.dp), style = MaterialTheme.typography.titleLarge)
                viewModel.selectedFittingProduct?.let { product ->
                    Row(Modifier.fillMaxWidth().border(1.dp, Hairline).clickable { viewModel.navigate(Route.PickGoods) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProductImage(product, Modifier.size(74.dp, 90.dp))
                        Column(Modifier.padding(horizontal = 14.dp).weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium)
                            Text("${product.categoryName} · ¥${product.price}", Modifier.padding(top = 5.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                            Text("已匹配${product.categoryName}提示词模板", Modifier.padding(top = 5.dp), color = Cinnabar, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("更换", color = InkMute)
                    }
                } ?: Box(Modifier.fillMaxWidth().height(78.dp).border(1.dp, Hairline).clickable { viewModel.navigate(Route.PickGoods) }, contentAlignment = Alignment.Center) {
                    Text("+ 从商城选择一件服装", color = InkMute)
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp).clickable { viewModel.privacyAgreed = !viewModel.privacyAgreed }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(viewModel.privacyAgreed, null, colors = CheckboxDefaults.colors(checkedColor = Ink, checkmarkColor = Cream))
                    Text("我已阅读并同意照片使用说明", style = MaterialTheme.typography.bodySmall)
                }
                InkButton("开始试衣流程演示", viewModel::startFittingDemo, Modifier.fillMaxWidth(), enabled = viewModel.privacyAgreed && (viewModel.fittingPhotoDemo || viewModel.fittingPhoto != null) && viewModel.selectedFittingProduct != null)
                Text("本应用演示照片选择、选衣与结果回看流程，不调用云端 AI 生图；流程记录保存在本机。", Modifier.padding(top = 10.dp), color = InkMute, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Row(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 20.dp).clickable { viewModel.navigate(Route.FittingRecords) }) {
                    Text("我的试衣记录", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("查看历史 ›", color = InkMute)
                }
            }
        }
        AnimatedVisibility(viewModel.isGenerating, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().background(InkDeep.copy(alpha = .88f)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Cream, trackColor = Cream.copy(alpha = .15f))
                    Text("正在准备试衣效果界面…", Modifier.padding(top = 22.dp), color = Cream, style = MaterialTheme.typography.titleMedium)
                    Text("演示模式 · 未上传照片 · 预计等待约 2 秒", Modifier.padding(top = 8.dp), color = Cream.copy(alpha = .55f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun PickGoodsScreen(viewModel: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        TopBar("选择试穿服装", viewModel::back, "AI FITTING")
        Text("仅展示已配置案例样品，后续可扩展到全部商品。", Modifier.padding(horizontal = 22.dp, vertical = 8.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
        LazyColumn(Modifier.padding(horizontal = 22.dp)) {
            items(DemoData.samples, key = { it.spu }) { product ->
                ProductListRow(product, { viewModel.pickFittingProduct(product) }, { viewModel.pickFittingProduct(product) })
            }
        }
    }
}

@Composable
fun FittingResultScreen(viewModel: AppViewModel) {
    val record = viewModel.selectedFittingRecord ?: viewModel.fittingRecords.firstOrNull()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("试衣效果", viewModel::back, "FITTING RESULT")
        if (record == null) EmptyState("还没有试衣记录", "返回试衣间", viewModel::back) else {
            Column(Modifier.padding(22.dp)) {
                Row(Modifier.fillMaxWidth().height(350.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).background(SoftPaper), contentAlignment = Alignment.Center) {
                        if (record.photo != null) AsyncImage(record.photo, "原始照片", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        else Icon(Icons.Outlined.Person, "演示人物", Modifier.size(160.dp), tint = Ink.copy(alpha = .17f))
                        Text("原始照片", Modifier.align(Alignment.BottomStart).background(Paper).padding(8.dp), style = MaterialTheme.typography.labelSmall)
                    }
                    Box(Modifier.weight(1f)) {
                        ProductImage(record.product, Modifier.fillMaxSize(), ContentScale.Fit)
                        Text("服装参考", Modifier.align(Alignment.BottomStart).background(Paper).padding(8.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Check, "完成", tint = Cinnabar)
                    Text("界面流程演示完成", Modifier.padding(start = 8.dp).weight(1f), style = MaterialTheme.typography.titleLarge)
                }
                Text("当前页面用于验证照片选择、选衣、生成等待和结果回看流程；展示的是原始照片与服装参考，并非真实上身合成图。", color = InkSoft, style = MaterialTheme.typography.bodyMedium)
                Text("试衣任务编号  ${record.taskNo}", Modifier.padding(top = 16.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                InkButton("购买这件 · ¥ ${record.product.price}", { viewModel.addToCart(record.product); viewModel.selectTab(com.silkreverie.app.model.RootTab.CART) }, Modifier.fillMaxWidth().padding(top = 24.dp))
                LineButton("再试一件", { viewModel.back(); viewModel.navigate(Route.PickGoods) }, Modifier.fillMaxWidth().padding(top = 10.dp))
            }
        }
    }
}

@Composable
fun FittingRecordsScreen(viewModel: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        TopBar("试衣记录", viewModel::back, "FITTING ARCHIVE")
        if (viewModel.fittingRecords.isEmpty()) EmptyState("还没有试衣记录", "返回试衣间", viewModel::back)
        else LazyColumn(Modifier.padding(horizontal = 22.dp)) {
            items(viewModel.fittingRecords, key = { it.taskNo }) { record ->
                Row(Modifier.fillMaxWidth().clickable { viewModel.openFittingRecord(record) }.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(record.product, Modifier.size(78.dp, 96.dp))
                    Column(Modifier.padding(start = 14.dp).weight(1f)) {
                        Text(record.product.name, style = MaterialTheme.typography.titleMedium)
                        Text(record.taskNo, Modifier.padding(top = 5.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
                        Text(record.status, Modifier.padding(top = 5.dp), color = Cinnabar, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Outlined.AutoAwesome, "查看")
                }
            }
        }
    }
}

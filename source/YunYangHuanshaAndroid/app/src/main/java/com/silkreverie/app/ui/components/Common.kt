package com.silkreverie.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.Product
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
fun WovenBackground(dark: Boolean, modifier: Modifier = Modifier) {
    val line = if (dark) Cream.copy(alpha = .055f) else Ink.copy(alpha = .045f)
    Canvas(modifier) {
        var x = -size.height
        while (x < size.width) {
            drawLine(line, Offset(x, 0f), Offset(x + size.height, size.height), 1f)
            x += 22f
        }
        var y = 10f
        while (y < size.height) {
            drawLine(line.copy(alpha = line.alpha * .65f), Offset(0f, y), Offset(size.width, y), 1f)
            y += 18f
        }
    }
}

@Composable
fun ProductImage(product: Product, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    Box(modifier.background(SoftPaper)) {
        if (product.imageRes != null) {
            Image(painterResource(product.imageRes), product.name, Modifier.fillMaxSize(), contentScale = contentScale)
        } else {
            WovenBackground(false, Modifier.fillMaxSize())
            Text("纱", Modifier.align(Alignment.Center), fontFamily = FontFamily.Serif, fontSize = 54.sp, color = Ink.copy(alpha = .11f))
        }
        if (product.isSample) {
            Text(
                "案例样品",
                Modifier.align(Alignment.TopEnd).background(Cinnabar).padding(horizontal = 8.dp, vertical = 5.dp),
                color = Cream,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun SectionHeader(label: String, title: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(label.uppercase(), color = InkMute, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(5.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, label: String = "SILKREVERIE") {
    Row(
        Modifier.fillMaxWidth().background(Paper).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onBack, Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "返回", tint = Ink) }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMute)
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun InkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    PressButton(text, onClick, modifier, Ink, Cream, enabled)
}

@Composable
fun LineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    PressButton(text, onClick, modifier, Color.Transparent, Ink, enabled, true)
}

@Composable
private fun PressButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    background: Color,
    foreground: Color,
    enabled: Boolean,
    outlined: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .97f else 1f, label = "按钮按压")
    Box(
        modifier.scale(scale).then(if (outlined) Modifier.border(1.dp, if (enabled) Ink else Hairline) else Modifier)
            .background(if (enabled) background else SoftPaper)
            .clickable(source, null, enabled = enabled, onClick = onClick)
            .height(52.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) foreground else InkMute, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clickable(onClick = onClick)) {
        ProductImage(product, Modifier.fillMaxWidth().aspectRatio(.78f).clip(RoundedCornerShape(2.dp)))
        Spacer(Modifier.height(10.dp))
        Text(product.name, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("¥ ${product.price}", Modifier.weight(1f), fontFamily = FontFamily.Serif, fontSize = 19.sp)
            IconButton(onAdd, Modifier.size(44.dp)) { Icon(Icons.Outlined.Add, "选择规格并加入购物袋", tint = Ink) }
        }
    }
}

@Composable
fun ProductListRow(product: Product, onClick: () -> Unit, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 18.dp)) {
        ProductImage(product, Modifier.width(116.dp).height(142.dp))
        Column(Modifier.padding(start = 18.dp).weight(1f)) {
            Text(product.categoryName.uppercase(), color = InkMute, style = MaterialTheme.typography.labelSmall)
            Text(product.name, Modifier.padding(top = 5.dp), style = MaterialTheme.typography.titleLarge)
            Text(product.desc, Modifier.padding(top = 7.dp), color = InkSoft, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("¥ ${product.price}", Modifier.weight(1f), fontFamily = FontFamily.Serif, fontSize = 22.sp)
                IconButton(onAdd, Modifier.size(44.dp)) { Icon(Icons.Outlined.Add, "选择规格并加入购物袋") }
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
}

@Composable
fun SkuSheet(
    product: Product?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    AnimatedVisibility(visible = product != null, enter = fadeIn(), exit = fadeOut()) {
        Box(Modifier.fillMaxSize().background(InkDeep.copy(alpha = .48f)).clickable(onClick = onDismiss))
    }
    AnimatedVisibility(
        visible = product != null,
        enter = slideInVertically(animationSpec = tween(260)) { it } + fadeIn(animationSpec = tween(260)),
        exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(animationSpec = tween(180))
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            product?.let { item ->
                var color by remember(item.spu) { mutableStateOf(item.colors.first()) }
                var size by remember(item.spu) { mutableStateOf(item.sizes.first()) }
                var quantity by remember(item.spu) { mutableStateOf(1) }
                Column(Modifier.fillMaxWidth().background(Paper).clickable(false) {}.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProductImage(item, Modifier.width(74.dp).height(88.dp))
                        Column(Modifier.padding(start = 16.dp).weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleLarge)
                            Text("¥ ${item.price}", Modifier.padding(top = 5.dp), fontFamily = FontFamily.Serif, fontSize = 22.sp)
                        }
                        IconButton(onDismiss) { Icon(Icons.Outlined.Close, "关闭") }
                    }
                    ChoiceGroup("颜色", item.colors, color) { color = it }
                    ChoiceGroup("尺码", item.sizes, size) { size = it }
                    Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("数量", Modifier.weight(1f), color = InkMute)
                        QuantitySelector(quantity, { if (quantity > 1) quantity-- }, { if (quantity < 99) quantity++ })
                    }
                    InkButton("确认加入 · ¥ ${item.price * quantity}", { onConfirm(color, size, quantity) }, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun ChoiceGroup(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Text(label, Modifier.padding(top = 18.dp, bottom = 10.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val active = option == selected
            Box(
                Modifier.weight(1f).widthIn(min = 48.dp).height(46.dp)
                    .border(1.dp, if (active) Ink else Hairline)
                    .background(if (active) Ink else Color.Transparent)
                    .clickable { onSelect(option) }, contentAlignment = Alignment.Center
            ) { Text(option, color = if (active) Cream else Ink, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
fun QuantitySelector(quantity: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.border(1.dp, Hairline), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onMinus, Modifier.size(44.dp)) { Text("−", fontSize = 22.sp) }
        Text(quantity.toString(), Modifier.width(34.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onPlus, Modifier.size(44.dp)) { Icon(Icons.Outlined.Add, "增加") }
    }
}

@Composable
fun EmptyState(title: String, action: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("裳", fontFamily = FontFamily.Serif, fontSize = 54.sp, color = Ink.copy(alpha = .13f))
        Text(title, Modifier.padding(top = 16.dp), color = InkMute)
        LineButton(action, onAction, Modifier.padding(top = 22.dp).width(160.dp))
    }
}

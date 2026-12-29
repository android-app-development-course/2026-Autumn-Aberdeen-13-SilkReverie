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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.LineButton
import com.silkreverie.app.ui.components.SectionHeader
import com.silkreverie.app.ui.theme.Cinnabar
import com.silkreverie.app.ui.theme.Cream
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkDeep
import com.silkreverie.app.ui.theme.InkMute

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    var code by remember { mutableStateOf("YY-CS-M-26-001") }
    var parsed by remember { mutableStateOf(false) }
    var contact by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(72.dp).background(InkDeep), contentAlignment = Alignment.Center) {
                Text("云", color = Cream, fontFamily = FontFamily.Serif, fontSize = 30.sp)
            }
            Column(Modifier.padding(start = 16.dp)) {
                Text(viewModel.currentUsername ?: "岭南体验官", style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (viewModel.currentUsername != null) "本地演示会员 · 已登录" else "会员编号 MB-2026-000001",
                    Modifier.padding(top = 5.dp),
                    color = InkMute,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
        ProfileCell("我的订单", "${viewModel.orders.size} 笔演示订单") { viewModel.navigate(Route.Orders) }
        ProfileCell("试衣记录", "${viewModel.fittingRecords.size} 条") { viewModel.navigate(Route.FittingRecords) }
        ProfileCell("收货地址", "管理默认地址") { viewModel.navigate(Route.Address) }
        ProfileCell("联系我们", "云漾焕纱课题组") { contact = true }
        SectionHeader("Code Lookup", "编号查询", Modifier.padding(top = 30.dp))
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                code, { code = it; parsed = false }, Modifier.weight(1f), singleLine = true,
                colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Ink, unfocusedIndicatorColor = Hairline)
            )
            InkButton("解析", { parsed = true }, Modifier.padding(start = 10.dp).height(46.dp))
        }
        if (parsed) CodeResult(code)
        Text("编号用于识别品类、性别、年份和流水号；SKU 可继续拼接颜色与尺码。", Modifier.padding(vertical = 20.dp), color = InkMute, style = MaterialTheme.typography.bodySmall)
        if (viewModel.currentUsername != null) {
            LineButton("退出本地账户", viewModel::logout, Modifier.fillMaxWidth().padding(top = 8.dp))
            Text(
                "退出只清除本次登录状态，不会删除本机已注册账户。",
                Modifier.padding(top = 12.dp, bottom = 20.dp),
                color = InkMute,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    if (contact) AlertDialog(
        onDismissRequest = { contact = false },
        title = { Text("联系我们", fontFamily = FontFamily.Serif) },
        text = { Text("云漾焕纱 · 金种子课题组\n合作商家：万象有衣\n本应用为移动智能应用开发课程演示项目。") },
        confirmButton = { TextButton({ contact = false }) { Text("关闭", color = Cinnabar) } },
        containerColor = com.silkreverie.app.ui.theme.Paper
    )
}

@Composable
private fun ProfileCell(title: String, meta: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(meta, color = InkMute, style = MaterialTheme.typography.bodySmall)
        Text("  →", color = InkMute)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
}

@Composable
private fun CodeResult(code: String) {
    val parts = code.uppercase().split("-")
    val valid = parts.size >= 5 && parts[0] == "YY"
    Column(Modifier.fillMaxWidth().padding(top = 16.dp).border(1.dp, Hairline).padding(16.dp)) {
        if (!valid) {
            Text("未识别，请输入如 YY-CS-M-26-001 的编号", color = Cinnabar, style = MaterialTheme.typography.bodySmall)
        } else {
            val category = mapOf("CS" to "衬衫", "WT" to "外套", "KZ" to "长裤", "TZ" to "套装", "PS" to "配饰")[parts[1]] ?: "未知品类"
            listOf("品类" to category, "性别" to if (parts[2] == "M") "男装" else "其他", "年份" to "20${parts[3]}", "流水号" to parts[4]).forEach { (label, value) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) { Text(label, Modifier.weight(1f), color = InkMute); Text(value) }
            }
        }
    }
}

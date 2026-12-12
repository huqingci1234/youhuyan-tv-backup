package com.youhuyan.tv

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.awt.FileDialog
import java.awt.Frame
import java.util.prefs.Preferences

private val prefs = Preferences.userRoot().node("com/youhuyan/tv/desktop")

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "尤湖沿影视") {
        WindowAppContent()
    }
}

@Composable
private fun WindowAppContent() {
    val saved = remember { prefs.get("sources", "").split("\n").filter { it.isNotBlank() } }
    var sources by remember { mutableStateOf(saved) }
    var address by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("纯净空壳：不预装影视源、接口或资源。") }

    fun persist(next: List<String>) {
        sources = next.distinct()
        prefs.put("sources", sources.joinToString("\n"))
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("尤湖沿影视", style = MaterialTheme.typography.headlineLarge)
                Text("Windows 桌面版 · 用户自主配置")
                Text("QQ群 571111598")
                HorizontalDivider()
                Text("添加你有权使用的配置")
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("配置网址（http / https）") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {
                        val value = address.trim()
                        if (value.startsWith("https://") || value.startsWith("http://")) {
                            persist(sources + "URL|$value")
                            address = ""
                            message = "网址已保存在本机；当前版本不请求、不解析该地址。"
                        } else message = "请输入有效的 http 或 https 地址。"
                    }) { Text("保存网址") }
                    OutlinedButton(onClick = {
                        val dialog = FileDialog(null as Frame?, "选择配置文件", FileDialog.LOAD)
                        dialog.isVisible = true
                        val file = dialog.file
                        val dir = dialog.directory
                        if (file != null && dir != null) {
                            persist(sources + "FILE|${java.io.File(dir, file).absolutePath}")
                            message = "文件路径已登记；当前版本不解析或执行文件内容。"
                        }
                    }) { Text("选择本地文件") }
                }
                Text("已登记配置：${sources.size}")
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sources) { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.removePrefix("URL|").removePrefix("FILE|"), modifier = Modifier.weight(1f))
                            TextButton(onClick = { persist(sources - item) }) { Text("删除") }
                        }
                    }
                }
                Text(message)
                Text("稳定优先 · 非必要不更新")
            }
        }
    }
}

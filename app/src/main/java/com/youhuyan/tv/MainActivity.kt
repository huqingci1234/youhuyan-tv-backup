package com.youhuyan.tv

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
        setContent { AppShell(tv) }
    }
}

private val bg = Color(0xFF101722)
private val panel = Color(0xFF1B2939)
private val muted = Color(0xFF9EADC0)

@Composable
private fun AppShell(isTv: Boolean) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("user_sources", 0) }
    var sources by remember {
        mutableStateOf(prefs.getStringSet("items", emptySet())!!.toList().sorted())
    }
    var url by remember { mutableStateOf("") }
    var showSources by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("这是纯净空壳：首次安装不附带任何影视接口。") }

    fun save(next: List<String>) {
        sources = next.distinct()
        prefs.edit().putStringSet("items", sources.toSet()).apply()
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            save(sources + "FILE|$uri")
            notice = "已添加本地配置文件。当前版本只登记文件，不解析或执行其中内容。"
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = bg, contentColor = Color(0xFFF4F7FB)) {
            Column(
                Modifier.fillMaxSize().padding(if (isTv) 32.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("尤湖沿影视", fontSize = if (isTv) 34.sp else 27.sp, fontWeight = FontWeight.Bold)
                        Text("纯净客户端 · 用户自主配置", color = muted, fontSize = 13.sp)
                    }
                    Text("QQ群 571111598", color = Color(0xFFB9C8DA), fontSize = 12.sp)
                }

                if (!showSources) {
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("欢迎使用", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            Text("本应用不预装影视源、接口地址或第三方资源。请在设置中自行添加你有权使用的配置。", color = muted, lineHeight = 23.sp)
                            Text("已添加配置：${sources.size} 项", color = Color(0xFFB9C8DA))
                            Button(onClick = { showSources = true }, modifier = Modifier.fillMaxWidth().focusable()) {
                                Text("接口与配置管理")
                            }
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("功能状态", fontWeight = FontWeight.SemiBold)
                            Text("当前版本为客户端基础壳：配置登记与本地保存正在接入；影视源解析、搜索、播放内核尚未实现。", color = muted, lineHeight = 22.sp)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("接口与配置管理", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showSources = false }) { Text("返回首页") }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("添加配置网址", fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(),
                                singleLine = true, label = { Text("https://…") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                            )
                            Button(
                                onClick = {
                                    val value = url.trim()
                                    if (value.startsWith("https://") || value.startsWith("http://")) {
                                        save(sources + "URL|$value")
                                        url = ""
                                        notice = "网址已保存到本机；当前版本尚未请求或解析该地址。"
                                    } else notice = "请输入有效的 http 或 https 地址。"
                                },
                                modifier = Modifier.fillMaxWidth().focusable()
                            ) { Text("保存网址") }
                            OutlinedButton(
                                onClick = { filePicker.launch(arrayOf("application/json", "application/xml", "text/xml", "text/plain", "*/*")) },
                                modifier = Modifier.fillMaxWidth().focusable()
                            ) { Text("从设备选择配置文件") }
                        }
                    }
                    Text("我的配置（${sources.size}）", fontWeight = FontWeight.SemiBold)
                    if (sources.isEmpty()) {
                        Text("列表为空。应用不会自动添加任何接口。", color = muted)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            items(sources) { item ->
                                val display = item.removePrefix("URL|").removePrefix("FILE|")
                                Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(if (item.startsWith("FILE|")) "本地文件" else "网址配置", fontWeight = FontWeight.Medium)
                                            Text(display, color = muted, fontSize = 11.sp, maxLines = 2)
                                        }
                                        TextButton(onClick = { save(sources - item) }) { Text("删除") }
                                    }
                                }
                            }
                        }
                    }
                    Text(notice, color = muted, fontSize = 12.sp)
                }

                if (!showSources) {
                    Text(notice, color = muted, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                }
                Text("稳定优先 · 非必要不更新", color = Color(0xFF8294A9), fontSize = 12.sp)
            }
        }
    }
}

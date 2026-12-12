package com.youhuyan.tv

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isTv = (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
        setContent { HomeScreen(isTv) }
    }
}

@Composable
private fun HomeScreen(isTv: Boolean) {
    var keyword by remember { mutableStateOf("") }
    val categories = listOf("电影", "电视剧", "综艺", "动漫", "短剧")
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF101722), contentColor = Color(0xFFF4F7FB)) {
            Column(
                Modifier.fillMaxSize().padding(if (isTv) 36.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(if (isTv) 24.dp else 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("尤湖沿影视", fontSize = if (isTv) 34.sp else 28.sp, fontWeight = FontWeight.Bold)
                        Text("稳定 · 简洁 · 多平台", color = Color(0xFF9EADC0), fontSize = 13.sp)
                    }
                    Text("QQ群 571111598", color = Color(0xFFB9C8DA), fontSize = 12.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2939)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("搜索影视", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(Modifier.weight(1f), color = Color(0xFF0F1925), shape = RoundedCornerShape(12.dp)) {
                                BasicTextField(
                                    value = keyword, onValueChange = { keyword = it }, singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    decorationBox = { inner ->
                                        if (keyword.isEmpty()) Text("输入电影或电视剧名称", color = Color(0xFF7F91A7))
                                        inner()
                                    }
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(onClick = { }) { Text("搜索") }
                        }
                    }
                }
                Text("内容分类", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(categories) { category -> OutlinedButton(onClick = { }, modifier = Modifier.focusable()) { Text(category) } }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2939)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text("项目初始化完成", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("当前为基础界面预览。影视源管理、搜索结果、播放内核和弹幕功能尚未接入。", color = Color(0xFFB4C1D0), lineHeight = 22.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("版本 0.1.0 · 开发测试版", color = Color(0xFF8FA2B8), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("稳定优先 · 非必要不更新", color = Color(0xFF8294A9), fontSize = 12.sp)
            }
        }
    }
}

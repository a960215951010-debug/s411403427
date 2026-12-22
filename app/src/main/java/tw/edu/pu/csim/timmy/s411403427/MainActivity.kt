package tw.edu.pu.csim.timmy.s411403427

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.timmy.s411403427.ui.theme.S411403427Theme

data class AnimalItem(
    val resId: Int,
    val label: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S411403427Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    val animalItems = listOf(
        AnimalItem(R.drawable.fish, "幸福魚 (fish)", "fish"),
        AnimalItem(R.drawable.sheep, "喜樂羊 (sheep)", "sheep"),
        AnimalItem(R.drawable.dove, "平安鴿 (dove)", "dove")
    )

    var selectedAnimal by remember { mutableStateOf(animalItems.first()) }
    var statusMessage by remember { mutableStateOf("請畫出 ${selectedAnimal.label}") }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // 左欄：標題、目前指定動物提示、可上下捲動並點選的動物列表
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(195.dp)
        ) {
            Text(
                text = "動物塗鴉 (陳冠宇)",
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "請畫出 ${selectedAnimal.label}",
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(animalItems) { item ->
                    val isSelected = item.resId == selectedAnimal.resId
                    Image(
                        painter = painterResource(id = item.resId),
                        contentDescription = item.description,
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Color(0xFFE3F2FD) else Color.Transparent
                            )
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) Color.Blue else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(4.dp)
                            .clickable {
                                selectedAnimal = item
                                statusMessage = "請畫出 ${item.label}"
                            }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 右欄：按鈕列 + 藍框 Canvas 畫布
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { /* 下一題接辨識邏輯 */ }) {
                    Text("辨識")
                }
                Button(onClick = {
                    statusMessage = "請畫出 ${selectedAnimal.label}"
                }) {
                    Text("清除")
                }
                Text(
                    text = statusMessage,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.Blue)
            ) {
                // 下一題接手指繪圖路徑
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun GreetingPreview() {
    S411403427Theme {
        ExamScreen()
    }
}
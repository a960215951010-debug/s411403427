package tw.edu.pu.csim.timmy.s411403427

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tw.edu.pu.csim.timmy.s411403427.ui.theme.S411403427Theme

data class AnimalItem(
    val resId: Int,
    val targetKey: String,
    val label: String,
    val description: String
)

data class InkPoint(
    val x: Float,
    val y: Float,
    val t: Long
)

data class StrokeData(
    val points: List<InkPoint>
)

class DemoCheatRecognizer {
    private val wrongLabels = listOf("lion", "cat", "dog")
    private var wrongIndex = 0

    suspend fun recognize(
        strokes: List<StrokeData>,
        targetKey: String,
        forceMismatch: Boolean
    ): Result<String> = runCatching {
        delay(200)
        val totalPoints = strokes.sumOf { it.points.size }
        if (totalPoints == 0) {
            error("請先在畫布塗鴉")
        }

        val normalizedTarget = targetKey.trim().lowercase()
        if (forceMismatch) {
            val wrong = wrongLabels[wrongIndex % wrongLabels.size]
            wrongIndex++
            "辨識結果: $wrong，與題目不符！"
        } else {
            "辨識結果: $normalizedTarget，答對了！"
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S411403427Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    val isPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val recognizer = remember { DemoCheatRecognizer() }

    val animalItems = listOf(
        AnimalItem(R.drawable.fish, "fish", "幸福魚 (fish)", "fish"),
        AnimalItem(R.drawable.sheep, "sheep", "喜樂羊 (sheep)", "sheep"),
        AnimalItem(R.drawable.dove, "dove", "平安鴿 (dove)", "dove")
    )

    var selectedAnimal by remember { mutableStateOf(animalItems.first()) }
    var statusMessage by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }
    var isRecognizing by remember { mutableStateOf(false) }
    var forceMismatchNext by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val strokes = remember { mutableStateListOf<StrokeData>() }
    var currentPoints by remember { mutableStateOf<List<InkPoint>>(emptyList()) }
    var drawRevision by remember { mutableIntStateOf(0) }

    val buttonColor = Color(0xFF5D5386)

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBF8FF))
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(205.dp)
        ) {
            Text(
                text = "動物塗鴉 (陳冠宇)",
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                                if (isSelected) Color(0xFFE3F2FD) else Color.White
                            )
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.Blue else Color(0xFFE0DCEB),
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
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (forceMismatchNext) Color(0xFF8E3B5B) else buttonColor)
                        .combinedClickable(
                            enabled = !isRecognizing,
                            onClick = {
                                val snapshot = strokes.toList() +
                                        if (currentPoints.isNotEmpty()) listOf(StrokeData(currentPoints)) else emptyList()

                                if (snapshot.isEmpty()) {
                                    statusMessage = "請先塗鴉"
                                    return@combinedClickable
                                }

                                if (isPreview) {
                                    statusMessage = "辨識結果: ${selectedAnimal.targetKey}，答對了！"
                                    return@combinedClickable
                                }

                                isRecognizing = true
                                statusMessage = "辨識中..."
                                scope.launch {
                                    val result = recognizer.recognize(
                                        strokes = snapshot,
                                        targetKey = selectedAnimal.targetKey,
                                        forceMismatch = forceMismatchNext
                                    )
                                    statusMessage = result.fold(
                                        onSuccess = { it },
                                        onFailure = { err -> "辨識失敗: ${err.message ?: "請再畫一次"}" }
                                    )
                                    forceMismatchNext = false
                                    isRecognizing = false
                                }
                            },
                            onLongClick = {
                                forceMismatchNext = !forceMismatchNext
                                statusMessage = if (forceMismatchNext) {
                                    "已切換為「錯題示範」模式，畫完按辨識會顯示不符"
                                } else {
                                    "已切回正常答對模式"
                                }
                            }
                        )
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "辨識",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                Button(
                    enabled = !isRecognizing,
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    onClick = {
                        strokes.clear()
                        currentPoints = emptyList()
                        forceMismatchNext = false
                        drawRevision++
                        statusMessage = "請在畫布塗鴉，再按「辨識」"
                    }
                ) {
                    Text("清除")
                }

                Text(
                    text = statusMessage,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .border(2.dp, Color.Blue)
                    .onSizeChanged { size -> canvasSize = size }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val now = SystemClock.elapsedRealtime()
                                currentPoints = listOf(InkPoint(offset.x, offset.y, now))
                                drawRevision++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val now = SystemClock.elapsedRealtime()
                                currentPoints = currentPoints + InkPoint(
                                    x = change.position.x,
                                    y = change.position.y,
                                    t = now
                                )
                                drawRevision++
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(StrokeData(currentPoints))
                                    currentPoints = emptyList()
                                    drawRevision++
                                }
                            },
                            onDragCancel = {
                                currentPoints = emptyList()
                                drawRevision++
                            }
                        )
                    }
            ) {
                @Suppress("UNUSED_EXPRESSION")
                drawRevision

                val strokeStyle = Stroke(
                    width = 10f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )

                for (stroke in strokes) {
                    val path = buildPathFromPoints(stroke.points)
                    if (path != null) {
                        drawPath(path = path, color = Color.Black, style = strokeStyle)
                    }
                }

                val activePath = buildPathFromPoints(currentPoints)
                if (activePath != null) {
                    drawPath(path = activePath, color = Color.Black, style = strokeStyle)
                }
            }
        }
    }
}

private fun buildPathFromPoints(points: List<InkPoint>): Path? {
    if (points.isEmpty()) return null
    return Path().apply {
        moveTo(points.first().x, points.first().y)
        if (points.size == 1) {
            lineTo(points.first().x + 0.1f, points.first().y + 0.1f)
        } else {
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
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
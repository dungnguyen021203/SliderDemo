package com.example.sliderdemo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun VideoTrimmer(
    thumbnails: List<ImageBitmap>, // Danh sách ảnh thu nhỏ
    modifier: Modifier = Modifier
) {
    // Độ rộng của mỗi tay cầm
    val handleWidth = 20.dp
    // Chiều cao của toàn bộ thanh trượt
    val trimmerHeight = 80.dp
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trimmerHeight)
    ) {
        val totalWidth = this.maxWidth // Tổng chiều rộng có sẵn

        // Vị trí của tay cầm trái và phải, tính bằng pixel (px)
        var startOffset by remember { mutableStateOf(0f) }

        var endOffset by remember(totalWidth, handleWidth) {
            mutableStateOf(with(density) { totalWidth.toPx() - handleWidth.toPx() })
        }

        // 1. LazyRow cho các ảnh thu nhỏ (nền)
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(thumbnails) { thumbnail ->
                Image(
                    bitmap = thumbnail,
                    contentDescription = "Video thumbnail",
                    modifier = Modifier
                        .height(trimmerHeight - 10.dp) // Nhỏ hơn một chút để thấy khung
                        .aspectRatio(9f / 16f), // Tỷ lệ dọc
                    contentScale = ContentScale.Crop
                )
            }
        }

        // 2. Lớp phủ (Overlay) cho vùng không được chọn
        // Vùng tối bên trái
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(with(LocalDensity.current) { startOffset.toDp() })
                .background(Color.Black.copy(alpha = 0.5f))
                .align(Alignment.CenterStart)
        )
        // Vùng tối bên phải
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(with(LocalDensity.current) { (totalWidth.toPx() - endOffset - handleWidth.toPx()).toDp() })
                .background(Color.Black.copy(alpha = 0.5f))
                .align(Alignment.CenterEnd)
        )

        // 3. Khung viền và các tay cầm
        Box(
            modifier = Modifier
                .offset { IntOffset(startOffset.roundToInt(), 0) }
                .width(with(LocalDensity.current) { (endOffset - startOffset + handleWidth.toPx()).toDp() })
                .fillMaxHeight()
                .border(2.dp, Color(0xFFFFA500)) // Màu cam cho viền
        ) {
            // Tay cầm bên trái (Start Handle)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(handleWidth)
                    .fillMaxHeight()
                    .background(Color(0xFFFFA500)) // Màu cam
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val newStartOffset = (startOffset + dragAmount.x).coerceIn(
                                0f,
                                endOffset - handleWidth.toPx() * 2 // Đảm bảo không vượt qua tay cầm phải
                            )
                            startOffset = newStartOffset
                        }
                    }
            ) {
                // Bạn có thể thêm icon mũi tên vào đây
                Text("<", color = Color.White, modifier = Modifier.align(Alignment.Center))
            }

            // Tay cầm bên phải (End Handle)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(handleWidth)
                    .fillMaxHeight()
                    .background(Color(0xFFFFA500)) // Màu cam
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val newEndOffset = (endOffset + dragAmount.x).coerceIn(
                                startOffset + handleWidth.toPx() * 2, // Đảm bảo không vượt qua tay cầm trái
                                totalWidth.toPx() - handleWidth.toPx()
                            )
                            endOffset = newEndOffset
                        }
                    }
            ) {
                // Bạn có thể thêm icon mũi tên vào đây
                Text(">", color = Color.White, modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun MyVideoEditorScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // ... Các thành phần khác như Video Player ...

        Spacer(modifier = Modifier.height(32.dp))

        // Tạo danh sách ảnh thu nhỏ giả để demo
        val dummyThumbnails = remember {
            List(20) { ImageBitmap(80, 120) } // Thay thế bằng ảnh thật của bạn
        }

        Text("Cắt video:")
        VideoTrimmer(thumbnails = dummyThumbnails)

        // ... Các thành phần khác ...
    }
}


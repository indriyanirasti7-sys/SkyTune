package com.rasti.skytune.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rasti.skytune.ui.theme.InkText
import com.rasti.skytune.ui.theme.PrimaryCoral

// 1. Bentuk Sudut Pixel (Stepped Corners)
fun SteppedPixelShape(stepSize: Float = 20f): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, stepSize)
    lineTo(stepSize, stepSize)
    lineTo(stepSize, 0f)
    lineTo(w - stepSize, 0f)
    lineTo(w - stepSize, stepSize)
    lineTo(w, stepSize)
    lineTo(w, h - stepSize)
    lineTo(w - stepSize, h - stepSize)
    lineTo(w - stepSize, h)
    lineTo(stepSize, h)
    lineTo(stepSize, h - stepSize)
    lineTo(0f, h - stepSize)
    close()
}

// 2. Pixel Card (Kotak dengan Border & Hard Shadow)
@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    borderColor: Color = InkText,
    shadowColor: Color = InkText,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = SteppedPixelShape()
    Box(
        modifier = modifier
            .drawBehind {
                // Hard shadow offset
                drawPath(
                    path = Path().apply {
                        addRect(androidx.compose.ui.geometry.Rect(Offset(8f, 8f), size) )
                    },
                    color = shadowColor
                )
            }
            .background(backgroundColor, shape)
            .border(3.dp, borderColor, shape)
            .padding(16.dp)
    ) {
        Column(content = content)
    }
}

// 3. Pixel Button (Tombol dengan Efek Press-down)
@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = PrimaryCoral,
    textColor: Color = Color.White
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Animasi saat ditekan: geser sedikit
    val offset = if (isPressed) 4.dp else 0.dp
    val shape = SteppedPixelShape(stepSize = 12f)
    val shadowOffset = if (isPressed) 2f else 8f

    Box(
        modifier = modifier
            .offset(x = offset, y = offset)
            .drawBehind {
                drawPath(
                    path = Path().apply {
                        addRect(androidx.compose.ui.geometry.Rect(Offset(shadowOffset, shadowOffset), size) )
                    },
                    color = InkText
                )
            }
            .background(backgroundColor, shape)
            .border(3.dp, InkText, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// 4. Pixel Text Field (Input Teks dengan Border Pixel)
@Composable
fun PixelTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Ketik di sini...",
    backgroundColor: Color = Color.White
) {
    val shape = SteppedPixelShape(stepSize = 12f)

    Box(
        modifier = modifier
            .background(backgroundColor, shape)
            .border(3.dp, InkText, shape)
            .padding(12.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = Color.Gray,
                fontSize = 16.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = InkText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
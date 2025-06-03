package com.medatisco.atisel.ui.view.ui.custom_view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medatisco.atisel.R
import java.text.DecimalFormat
import kotlin.math.max
import kotlin.math.min

@Composable
fun CircularStepper(
    onUpClick: () -> Unit,
    onDownClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minimumValue: Float = 0f,
    maximumValue: Float = 100f,
    currentValue: Float = minimumValue,
    title: String = "",
    unitTitle: String = "%"
) {
    val textMeasurer = rememberTextMeasurer()
    val sweepAngle = 360f / (maximumValue - minimumValue) * currentValue
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val length = min(size.width, size.height)
            val borderWidth = 20f * length / 386f
            val radius = (length - borderWidth) / 2
            val textScale = length / 386f
            val valueTextLayoutResult: TextLayoutResult = textMeasurer.measure(
                text = buildAnnotatedString {
                    append(DecimalFormat("#.##").format(currentValue))
                    withStyle(SpanStyle(Color(0xFFFA8F2D), (61 * textScale).toSp())) {
                        append(unitTitle)
                    }
                },
                style = TextStyle(fontSize = (73 * textScale).toSp())
            )
            val titleTextLayoutResult: TextLayoutResult = textMeasurer.measure(
                text = title,
                style = TextStyle(fontSize = (25 * textScale).toSp())
            )
            inset(size.width / 2 - radius, size.height / 2 - radius) {
                drawArc(
                    startAngle = 270f + 5f, // 270 is 0 degree
                    sweepAngle = max(sweepAngle - 10f, 0f),
                    useCenter = false,
                    color = Color(0xFFFA8F2D),
                    style = Stroke(width = borderWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    startAngle = 270f - 5f, // 270 is 0 degree
                    sweepAngle = min(sweepAngle - 360f + 10f, 0f),
                    useCenter = false,
                    color = Color(0xFFE4E4E4),
                    style = Stroke(width = borderWidth, cap = StrokeCap.Round)
                )
                drawText(
                    valueTextLayoutResult,
                    topLeft = Offset(
                        radius - valueTextLayoutResult.size.width / 3,
                        radius - valueTextLayoutResult.size.height * 2 / 3
                    )
                )
                drawText(
                    titleTextLayoutResult,
                    topLeft = Offset(
                        radius - titleTextLayoutResult.size.width / 2,
                        radius + valueTextLayoutResult.size.height / 3
                    )
                )
            }
        }
        Button(
            onClick = {
                if (enabled && currentValue < maximumValue)
                    onUpClick()
            },
            Modifier
                .align(BiasAlignment(0f, -.65f))
                .fillMaxHeight(.05f)
                .fillMaxWidth(.1f),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFA8F2D),
                Color.Transparent,
                Color(0x80FA8F2D)
            ),
            enabled = enabled && currentValue < maximumValue,
            contentPadding = PaddingValues(0.dp)
        ) {
            Image(
                painterResource(R.drawable.stepper_up_icon),
                contentDescription = "Up",
                Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(
                    if (enabled && currentValue < maximumValue) Color(0xFFFA8F2D)
                    else Color(0x80FA8F2D)
                )
            )
        }
        Button(
            onClick = {
                if (enabled && currentValue > minimumValue)
                    onDownClick()
            },
            Modifier
                .align(BiasAlignment(0f, .65f))
                .fillMaxHeight(.05f)
                .fillMaxWidth(.1f),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFA8F2D),
                Color.Transparent,
                Color(0x80FA8F2D)
            ),
            enabled = enabled && currentValue > minimumValue,
            contentPadding = PaddingValues(0.dp)
        ) {
            Image(
                painterResource(R.drawable.stepper_down_icon),
                contentDescription = "Down",
                Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(
                    if (enabled && currentValue > minimumValue) Color(0xFFFA8F2D)
                    else Color(0x80FA8F2D)
                )
            )
        }
    }
}

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun CircularStepperPreview() {
    CircularStepper(
        onUpClick = { /*TODO*/ },
        onDownClick = { /*TODO*/ },
        Modifier.size(386.dp),
        currentValue = 30f
    )
}
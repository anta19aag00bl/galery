package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.GalleryRepository
import com.example.data.PhotoEntity
import com.example.data.SheikahFilterMode
import com.example.ui.theme.SheikahBackground
import com.example.ui.theme.SheikahBackgroundDeep
import com.example.ui.theme.SheikahCyan
import java.io.File

@Composable
fun SheikahSlateBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SheikahBackgroundDeep,
                        SheikahBackground,
                        Color(0xFF0E1A24)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 56.dp.toPx()
            val lineColor = SheikahCyan.copy(alpha = 0.04f)
            val nodeColor = SheikahCyan.copy(alpha = 0.08f)

            var x = gridStep / 2f
            while (x < size.width) {
                drawLine(
                    color = lineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += gridStep
            }

            var y = gridStep / 2f
            while (y < size.height) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Subtle Sheikah constellation circles in corners
            drawCircle(
                color = nodeColor,
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.92f, size.height * 0.12f),
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = nodeColor,
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.08f, size.height * 0.86f),
                style = Stroke(width = 1.5f)
            )
        }
        content()
    }
}

@Composable
fun SheikahEyeEmblem(
    modifier: Modifier = Modifier,
    tint: Color = SheikahCyan,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = (w * 0.075f).coerceAtLeast(1.8f)

        // Three upper lashes (BOTW Sheikah Eye)
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.10f),
            end = Offset(w * 0.50f, h * 0.28f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.22f, h * 0.19f),
            end = Offset(w * 0.33f, h * 0.33f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.78f, h * 0.19f),
            end = Offset(w * 0.67f, h * 0.33f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        // Almond eye contour
        val eyePath = Path().apply {
            moveTo(w * 0.12f, h * 0.50f)
            quadraticTo(w * 0.50f, h * 0.24f, w * 0.88f, h * 0.50f)
            quadraticTo(w * 0.50f, h * 0.76f, w * 0.12f, h * 0.50f)
            close()
        }
        drawPath(
            path = eyePath,
            color = tint,
            style = Stroke(width = strokeWidth)
        )

        // Inner pupil
        drawCircle(
            color = tint,
            radius = w * 0.11f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        // Teardrop below the eye
        val tearPath = Path().apply {
            moveTo(w * 0.50f, h * 0.72f)
            cubicTo(
                w * 0.61f, h * 0.83f,
                w * 0.59f, h * 0.93f,
                w * 0.50f, h * 0.93f
            )
            cubicTo(
                w * 0.41f, h * 0.93f,
                w * 0.39f, h * 0.83f,
                w * 0.50f, h * 0.72f
            )
            close()
        }
        drawPath(path = tearPath, color = tint)
    }
}

@Composable
fun SheikahCornerBrackets(
    modifier: Modifier = Modifier,
    color: Color = SheikahCyan,
    bracketLength: Dp = 14.dp,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val len = bracketLength.toPx().coerceAtMost(size.minDimension * 0.4f)
        val sw = strokeWidth.toPx()
        val inset = sw / 2f

        // Top-left
        drawLine(color, Offset(inset, inset), Offset(inset + len, inset), sw, StrokeCap.Square)
        drawLine(color, Offset(inset, inset), Offset(inset, inset + len), sw, StrokeCap.Square)
        // Top-right
        drawLine(color, Offset(size.width - inset - len, inset), Offset(size.width - inset, inset), sw, StrokeCap.Square)
        drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset, inset + len), sw, StrokeCap.Square)
        // Bottom-left
        drawLine(color, Offset(inset, size.height - inset - len), Offset(inset, size.height - inset), sw, StrokeCap.Square)
        drawLine(color, Offset(inset, size.height - inset), Offset(inset + len, size.height - inset), sw, StrokeCap.Square)
        // Bottom-right
        drawLine(color, Offset(size.width - inset - len, size.height - inset), Offset(size.width - inset, size.height - inset), sw, StrokeCap.Square)
        drawLine(color, Offset(size.width - inset, size.height - inset - len), Offset(size.width - inset, size.height - inset), sw, StrokeCap.Square)
    }
}

fun SheikahFilterMode.toComposeColorFilter(): ColorFilter? {
    val matrix = when (this) {
        SheikahFilterMode.NORMAL -> return null
        SheikahFilterMode.STASIS -> ColorMatrix(
            floatArrayOf(
                1.15f, 0.15f, 0f, 0f, 18f,
                0.05f, 0.98f, 0f, 0f, 8f,
                0f, 0f, 0.65f, 0f, -15f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        SheikahFilterMode.BOMB -> ColorMatrix(
            floatArrayOf(
                0.75f, 0f, 0.05f, 0f, -10f,
                0f, 1.05f, 0.12f, 0f, 8f,
                0.08f, 0.20f, 1.25f, 0f, 22f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        SheikahFilterMode.CRYONIS -> ColorMatrix(
            floatArrayOf(
                0.85f, 0.05f, 0.10f, 0f, 5f,
                0.05f, 1.05f, 0.15f, 0f, 14f,
                0.15f, 0.25f, 1.30f, 0f, 26f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        SheikahFilterMode.MAGNESIS -> ColorMatrix(
            floatArrayOf(
                1.25f, 0.10f, 0.05f, 0f, 16f,
                0.05f, 0.85f, 0.05f, 0f, -6f,
                0.10f, 0.05f, 0.95f, 0f, 4f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        SheikahFilterMode.MONOCHROME -> ColorMatrix().apply {
            setToSaturation(0f)
        }
    }
    return ColorFilter.colorMatrix(matrix)
}

@Composable
fun SheikahPhotoImage(
    photo: PhotoEntity,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    applyTransforms: Boolean = true
) {
    SheikahRawImage(
        filePath = photo.filePath,
        drawableName = photo.drawableName,
        filterMode = if (applyTransforms) photo.filterMode else SheikahFilterMode.NORMAL.id,
        rotationDegrees = if (applyTransforms) photo.rotationDegrees else 0,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun SheikahRawImage(
    filePath: String?,
    drawableName: String?,
    filterMode: String?,
    rotationDegrees: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val model: Any? = remember(filePath, drawableName) {
        when {
            !filePath.isNullOrBlank() -> File(filePath)
            !drawableName.isNullOrBlank() -> GalleryRepository.resolveDrawableResId(drawableName)
            else -> null
        }
    }
    val filter = remember(filterMode) {
        SheikahFilterMode.fromId(filterMode ?: SheikahFilterMode.NORMAL.id).toComposeColorFilter()
    }
    val rotation = (rotationDegrees ?: 0).toFloat()

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(model)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        colorFilter = filter,
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
        }
    )
}

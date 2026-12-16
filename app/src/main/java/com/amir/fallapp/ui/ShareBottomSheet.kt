package com.amir.fallapp.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.fallapp.R
import com.amir.fallapp.model.Data
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareBottomSheet(
    data: Data,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "پیش‌نمایش تصویر فال",
                fontSize = 18.sp,
                fontFamily = FontFamily(Font(R.font.estedad_medium)),
                color = Color(0xFF00838F)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = " فال حافظ ",
                        fontSize = 14.sp,
                        color = Color(0xFF00838F),
                        fontFamily = FontFamily(Font(R.font.estedad_medium))
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "عنوان: ${data.title}",
                        fontSize = 15.sp,
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                        color = Color(0xFF00838F)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = data.faalText,
                        fontSize = 13.sp,
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF00838F)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "تعبیر:\n${data.taabir}",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontFamily = FontFamily(Font(R.font.estedad_medium)),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "گرفته شده با اپلیکیشن فال حافظ 🌿",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontFamily = FontFamily(Font(R.font.estedad_medium))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    shareFallAsImage(context, data)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00838F))
            ) {
                Text(
                    text = "اشتراک‌گذاری تصویر",
                    fontFamily = FontFamily(Font(R.font.estedad_medium)),
                    fontSize = 16.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

fun shareFallAsImage(context: Context, data: Data) {
    val bitmap = createFallBitmap(data)
    val imagesDir = File(context.cacheDir, "images")
    if (!imagesDir.exists()) {
        imagesDir.mkdirs()
    }

    val imageFile = File(imagesDir, "fall_share.png")
    val outputStream = FileOutputStream(imageFile)
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    outputStream.flush()
    outputStream.close()

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری فال"))
}

fun createFallBitmap(data: Data): Bitmap {
    val width = 1080
    val padding = 60f

    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.BLACK
        textSize = 42f
    }

    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#00838F")
        textSize = 52f
        isFakeBoldText = true
    }

    val taabirTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 36f
    }

    val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.GRAY
        textSize = 32f
    }

    val contentWidth = (width - (padding * 2)).toInt()

    val titleText = " فال حافظ \n${data.title}"
    val titleLayout = StaticLayout.Builder.obtain(
        titleText,
        0,
        titleText.length,
        titlePaint,
        contentWidth
    ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

    val faalLayout = StaticLayout.Builder.obtain(
        data.faalText,
        0,
        data.faalText.length,
        textPaint,
        contentWidth
    ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

    val taabirContent = "تعبیر:\n${data.taabir}"
    val taabirLayout = StaticLayout.Builder.obtain(
        taabirContent,
        0,
        taabirContent.length,
        taabirTextPaint,
        contentWidth - 60
    ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

    val footerText = "گرفته شده با اپلیکیشن فال حافظ 🌿"
    val footerLayout = StaticLayout.Builder.obtain(
        footerText,
        0,
        footerText.length,
        footerPaint,
        contentWidth
    ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()

    val taabirCardHeight = taabirLayout.height + 80
    val totalHeight = (padding * 2 + titleLayout.height + 60 + faalLayout.height + 60 + taabirCardHeight + 60 + footerLayout.height + padding).toInt()

    val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#FAFAFA")
    }
    canvas.drawRect(0f, 0f, width.toFloat(), totalHeight.toFloat(), bgPaint)

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    val cardRect = RectF(20f, 20f, width - 20f, totalHeight - 20f)
    canvas.drawRoundRect(cardRect, 30f, 30f, cardPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#00838F")
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }
    canvas.drawRoundRect(cardRect, 30f, 30f, borderPaint)

    var currentY = padding + 20f

    canvas.save()
    canvas.translate(padding, currentY)
    titleLayout.draw(canvas)
    canvas.restore()
    currentY += titleLayout.height + 60f

    canvas.save()
    canvas.translate(padding, currentY)
    faalLayout.draw(canvas)
    canvas.restore()
    currentY += faalLayout.height + 60f

    val taabirBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#00838F")
        style = Paint.Style.FILL
    }
    val taabirRect = RectF(padding, currentY, width - padding, currentY + taabirCardHeight)
    canvas.drawRoundRect(taabirRect, 24f, 24f, taabirBoxPaint)

    canvas.save()
    canvas.translate(padding + 30f, currentY + 40f)
    taabirLayout.draw(canvas)
    canvas.restore()
    currentY += taabirCardHeight + 60f

    canvas.save()
    canvas.translate(padding, currentY)
    footerLayout.draw(canvas)
    canvas.restore()

    return bitmap
}

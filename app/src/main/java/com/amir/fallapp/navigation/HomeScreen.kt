package com.amir.fallapp.navigation

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.fallapp.R
import com.amir.fallapp.model.Data

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    fallData: Data?,
    isLoading: Boolean,
    errorMessage: String?,
    onGetFall: () -> Unit,
    onShare: (Data) -> Unit
) {
    var isplaying by remember(fallData?.audio) { mutableStateOf(false) }
    val AppFont = FontFamily(Font(R.font.estedad_medium))
    val Teal = Color(0xFF00838F)

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "در حال دریافت اطلاعات ...",
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                    )
                }
                errorMessage != null -> {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                    )
                }
                fallData != null -> {
                    val data = fallData
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 8.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                "غزل شماره ${data.number}",
                                fontFamily = AppFont,
                                fontSize = 13.sp,
                                color = Teal
                            )
                            Text(
                                data.title.ifBlank { "فال حافظ" },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 15.dp),
                                fontFamily = AppFont,
                                fontSize = 20.sp,
                                color = Teal
                            )
                            Text(
                                data.faalText,
                                modifier = Modifier.fillMaxWidth(),
                                fontFamily = AppFont,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 29.sp
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 18.dp))
                            Text("تعبیر", fontFamily = AppFont, fontSize = 17.sp, color = Teal)
                            Text(
                                data.taabir,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                fontFamily = AppFont,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 25.sp
                            )
                            Spacer(Modifier.height(20.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val mediaPlayer = remember(data.audio) {
                                    MediaPlayer().apply {
                                        setDataSource(data.audio)
                                        prepare()
                                    }
                                }

                                DisposableEffect(data.audio) {
                                    onDispose {
                                        mediaPlayer.release()
                                    }
                                }
                                Text(
                                    "گوش دادن به صورت صوتی", fontSize = 15.sp,
                                    fontFamily = FontFamily(Font(R.font.estedad_medium)),
                                )
                                Spacer(modifier.height(6.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FloatingActionButton(
                                        onClick = {
                                            if (isplaying) mediaPlayer.pause() else mediaPlayer.start()
                                            isplaying = !isplaying
                                        },
                                        shape = RoundedCornerShape(15.dp),
                                        containerColor = Color(0xFF00838F),
                                        contentColor = Color.White
                                    ) {
                                        Icon(
                                            painter = painterResource(
                                                if (isplaying) R.drawable.stop else R.drawable.play
                                            ),
                                            contentDescription = null
                                        )
                                    }

                                    FloatingActionButton(
                                        onClick = { onShare(data) },
                                        shape = RoundedCornerShape(15.dp),
                                        containerColor = Color(0xFF00838F),
                                        contentColor = Color.White
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.share),
                                            contentDescription = "اشتراک گذاری"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "فال حافظ آنلاین امروز همراه با تفسیر دقیق",
                        fontSize = 18.sp,
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                        color = Color(0xFF00838F),
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "برای نیت و گرفتن فال روی دکمه زیر کلیک کنید",
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        Button(
            onClick = onGetFall,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00838F)
            )
        ) {
            Text(
                "دیدن فال",
                fontFamily = FontFamily(Font(R.font.estedad_medium)),
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

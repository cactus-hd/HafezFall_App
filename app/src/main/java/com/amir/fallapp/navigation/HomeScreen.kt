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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.fallapp.R
import com.amir.fallapp.model.FallList
import com.amir.fallapp.ui.ShareBottomSheet
import com.amir.fallapp.utils.RetrofitInstance
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fallData by remember { mutableStateOf<FallList?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isplaying by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }

    fun fetchFallData() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitInstance.api.getFall()
                if (response.isSuccessful && response.body() != null) {
                    fallData = response.body()
                } else {
                    errorMessage = "خطا در پاسخ سرور: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "خطا در شبکه: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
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
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                    )
                }
                fallData != null -> {
                    val data = fallData!!.data
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "عنوان: ${data.title}",
                                color = Color(0xFF00838F),
                                fontFamily = FontFamily(Font(R.font.estedad_medium)),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "فال:\n${data.faalText}",
                                fontSize = 13.sp,
                                fontFamily = FontFamily(Font(R.font.estedad_medium)),
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF00838F)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "تعبیر:\n${data.taabir}",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily(Font(R.font.estedad_medium)),
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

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
                                                if (isplaying) {
                                                    R.drawable.stop
                                                } else {
                                                    R.drawable.play
                                                }
                                            ),
                                            contentDescription = null
                                        )
                                    }

                                    FloatingActionButton(
                                        onClick = {
                                            showShareSheet = true
                                        },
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
            onClick = { fetchFallData() },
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

    if (showShareSheet && fallData != null) {
        ShareBottomSheet(
            data = fallData!!.data,
            onDismiss = { showShareSheet = false }
        )
    }
}

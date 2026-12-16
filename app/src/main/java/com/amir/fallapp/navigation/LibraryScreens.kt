package com.amir.fallapp.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.fallapp.R
import com.amir.fallapp.storage.StoredFall

private val AppFont = FontFamily(Font(R.font.estedad_medium))
private val Teal = Color(0xFF00838F)

@Composable
fun ReadingListScreen(
    title: String,
    subtitle: String,
    readings: List<StoredFall>,
    emptyTitle: String,
    emptyDescription: String,
    isFavorite: (StoredFall) -> Boolean,
    onOpen: (StoredFall) -> Unit,
    onFavorite: (StoredFall) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp)) {
            Text(title, fontFamily = AppFont, fontSize = 21.sp, color = Teal)
            Text(
                subtitle,
                modifier = Modifier.padding(top = 3.dp),
                fontFamily = AppFont,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (readings.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(emptyTitle, fontFamily = AppFont, fontSize = 18.sp, color = Teal)
                Spacer(Modifier.height(8.dp))
                Text(
                    emptyDescription,
                    fontFamily = AppFont,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(readings, key = { it.key }) { reading ->
                    ReadingListItem(
                        reading = reading,
                        isFavorite = isFavorite(reading),
                        onOpen = { onOpen(reading) },
                        onFavorite = { onFavorite(reading) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingListItem(
    reading: StoredFall,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpen),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "غزل شماره ${reading.data.number}",
                        fontFamily = AppFont,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        reading.data.title.ifBlank { "فال حافظ" },
                        fontFamily = AppFont,
                        fontSize = 16.sp,
                        color = Teal
                    )
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        painter = painterResource(
                            if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                        ),
                        contentDescription = if (isFavorite) "برداشتن از نشان‌شده‌ها" else "نشان کردن",
                        tint = if (isFavorite) Color(0xFF00838F) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                reading.data.faalText,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpen)
                    .padding(top = 6.dp),
                fontFamily = AppFont,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.Start)) {
                Text("مشاهده کامل فال", fontFamily = AppFont, fontSize = 12.sp, color = Teal)
            }
        }
    }
}

@Composable
fun ReadingDetailScreen(
    reading: StoredFall,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("بازگشت", fontFamily = AppFont, color = Teal)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onFavorite) {
                Icon(
                    painter = painterResource(if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                    contentDescription = "نشان کردن فال",
                    tint = if (isFavorite) Teal else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    painter = painterResource(R.drawable.share),
                    contentDescription = "اشتراک‌گذاری",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "غزل شماره ${reading.data.number}",
                fontFamily = AppFont,
                fontSize = 13.sp,
                color = Teal
            )
            Text(
                reading.data.title.ifBlank { "فال حافظ" },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 15.dp),
                fontFamily = AppFont,
                fontSize = 20.sp,
                color = Teal
            )
            Text(
                reading.data.faalText,
                modifier = Modifier.fillMaxWidth(),
                fontFamily = AppFont,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 29.sp
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 18.dp))
            Text("تعبیر", fontFamily = AppFont, fontSize = 17.sp, color = Teal)
            Text(
                reading.data.taabir,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                fontFamily = AppFont,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 25.sp
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00838F)
                )
            ) {
                Text("اشتراک‌گذاری فال", fontFamily = AppFont)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    historyCount: Int,
    favoritesCount: Int,
    onDarkThemeChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("تنظیمات", fontFamily = AppFont, fontSize = 21.sp, color = Teal)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("حالت تاریک", fontFamily = AppFont, fontSize = 15.sp)
                    Text(
                        "ظاهر برنامه را تیره یا روشن کن.",
                        fontFamily = AppFont,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = darkTheme,
                    onCheckedChange = onDarkThemeChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Teal,
                        checkedThumbColor = Color.White
                    )
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اطلاعات برنامه", fontFamily = AppFont, fontSize = 15.sp, color = Teal)
                Text("تاریخچه: $historyCount فال", fontFamily = AppFont, fontSize = 13.sp)
                Text("نشان‌شده‌ها: $favoritesCount فال", fontFamily = AppFont, fontSize = 13.sp)
                Text(
                    "فال‌ها و نشان‌شده‌ها فقط روی همین دستگاه ذخیره می‌شوند.",
                    fontFamily = AppFont,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text("مدیریت داده‌ها", fontFamily = AppFont, fontSize = 15.sp, color = Teal)
                TextButton(
                    onClick = { showClearDialog = true },
                    enabled = historyCount > 0
                ) {
                    Text("پاک کردن تاریخچه", fontFamily = AppFont, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("پاک کردن تاریخچه؟", fontFamily = AppFont) },
            text = { Text("این کار فقط تاریخچه فال‌ها را پاک می‌کند و نشان‌شده‌ها باقی می‌مانند.", fontFamily = AppFont) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("پاک کن", fontFamily = AppFont, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("انصراف", fontFamily = AppFont)
                }
            }
        )
    }
}


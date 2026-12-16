package com.amir.fallapp.navigation

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amir.fallapp.model.FallList
import com.amir.fallapp.utils.RetrofitInstance
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {

    val scope = rememberCoroutineScope()


    var fallData by remember { mutableStateOf<FallList?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }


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
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {



        when {
            isLoading -> {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text("در حال دریافت اطلاعات ...")
            }
            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }
            fallData != null -> {
                val data = fallData!!.data
                Text(
                    text = "عنوان: ${data.title}",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "فال:\n${data.faalText}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "تعبیر:\n${data.taabir}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

        }

        Column(
            modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Button(
                onClick = { fetchFallData() },
                enabled = !isLoading
            ) {
                Text("دیدن فال")
            }


        }




    }
}

package com.medatisco.atisel.ui.view.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.theme.AtiselTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.splash_loading))
    val clipSpecs = LottieClipSpec.Progress(0.2f, 0.5f)
    Column(
        modifier
            .fillMaxSize()
            .padding(top = 50.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(R.drawable.splash_image),
            stringResource(R.string.app_name),
            Modifier.size(723.dp, 295.dp)
        )
        Text(
            "Making Device Ready",
            modifier = Modifier.padding(top = 50.dp),
            color = Color(0xFF43584A),
            fontSize = 19.sp,
            fontWeight = FontWeight(400)
        )
        Box(
            modifier = Modifier
                .size(150.dp)
                .padding(top = 50.dp, start = 50.dp)
                .align(Alignment.CenterHorizontally),
        ) {
            CircularProgressIndicator(
                color = Color(0xFF43584A),
                strokeWidth = 8.dp,
                modifier = Modifier.size(60.dp)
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
fun SplashPreview() {
    AtiselTheme {
        SplashScreen()
    }
}
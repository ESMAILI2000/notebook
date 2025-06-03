package com.medatisco.atisel.ui.view.ui.welcome

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android_serialport_api.SerialPort
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.theme.AtiselTheme



@SuppressLint("CoroutineCreationDuringComposition", "SuspiciousIndentation")
@Composable
fun WelcomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(top = 50.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {

        Text(
            "welcome",
            modifier = Modifier.padding(top = 50.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 85.sp,
            fontWeight = FontWeight(400),
            fontFamily = FontFamily(Font(R.font.raleway))
        )
        Box(
            modifier = Modifier
                .size(150.dp)
                .padding(top = 50.dp, start = 50.dp)
                .align(Alignment.CenterHorizontally),
        ) {
            CircularProgressIndicator(
                color = Color(0xFFFA8F2D),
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
fun WelcomePreview() {
    AtiselTheme {
        WelcomeScreen()
    }
}
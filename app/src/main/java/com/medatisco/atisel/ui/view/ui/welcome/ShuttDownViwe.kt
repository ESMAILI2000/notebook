package com.medatisco.atisel.ui.view.ui.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.theme.AtiselTheme

@Composable
fun ShuttDownScreen(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(top = 50.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(R.drawable.logo),
            stringResource(R.string.app_name),
            Modifier
                .size(381.dp, 215.dp)
                .padding(start = 0.dp, top = 0.dp)
        )
        Text(
            "Shutting down",
            modifier = Modifier.padding(top = 0.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 50.sp,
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
fun ShuttDownPreview() {
    AtiselTheme {
        ShuttDownScreen()
    }
}
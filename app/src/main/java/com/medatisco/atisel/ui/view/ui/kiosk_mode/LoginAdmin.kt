package com.medatisco.atisel.ui.view.ui.kiosk_mode

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.custom_view.BoxedTextInput
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LoginAdminScreen(
    onAdminClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var password by rememberSaveable { mutableStateOf("") }
    var chengedPasswordlength by rememberSaveable { mutableStateOf(0) }
    var maskedPassword by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    var error by rememberSaveable { mutableStateOf(false) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }

    Box(modifier.fillMaxSize()) {
        if (shuttDownDialog == 1) {
            Dialog(
                onDismissRequest = { /*TODO*/ },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                onDialogClicked()
                Column(
                    Modifier
                        .size(694.dp, 365.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White),
                    Arrangement.Center,
                    Alignment.CenterHorizontally
                ) {
                    Text(
                        "Shutting down",
                        color = Color(0xFF363636),
                        fontSize = 43.sp,
                        fontWeight = FontWeight(600)
                    )
                    Text(
                        "Are you sure to turn off the device?",
                        Modifier.padding(top = 20.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 23.sp,
                        fontWeight = FontWeight(500)
                    )
                    Row(Modifier.padding(top = 60.dp)) {
                        Button(
                            onClick = {
                                shuttDownDialog = 0
                                MySharedPreferences.setUiOff(context, 0)
                                onShuttDownClicked()
                                onDialogClicked()
                            },
                            Modifier.size(268.dp, 74.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonColors(
                                Color(0xFFFA8F2D),
                                Color.White,
                                Color(0xFFB0B0B0),
                                Color.White
                            )
                        ) {
                            Text(
                                "Yes",
                                fontSize = 25.sp,
                                fontWeight = FontWeight(500)
                            )
                        }
                        Button(
                            onClick = {
                                shuttDownDialog = 0
                                MySharedPreferences.setUiOff(context, 0)
                                send(11, 2.toByte())
                                onDialogClicked()
                            },
                            Modifier
                                .padding(start = 20.dp)
                                .size(268.dp, 74.dp)
                                .clickable {
                                    shuttDownDialog = 0
                                }
                                .border(1.dp, Color(0x80FA8F2D), RoundedCornerShape(15.dp)),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonColors(
                                Color.Transparent,
                                Color(0xFF363636),
                                Color.Transparent,
                                Color(0xFF363636)
                            )
                        ) {
                            Text(
                                "No",
                                fontSize = 25.sp,
                                fontWeight = FontWeight(500)
                            )
                        }
                    }
                }
            }
        }
        if (error) {

        } else {
            Text(
                "Password",
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 31.dp),
                color = Color(0xFFFA8F2D),
                fontSize = 38.sp,
                fontWeight = FontWeight(500)
            )
        }
        Column(
            Modifier
                .align(Alignment.Center)
                .size(1204.dp, 560.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFFF4F4F4)),
            Arrangement.Center,
            Alignment.CenterHorizontally
        ) {
            Text(
                "Enter password",
                color = Color(0xFF363636),
                fontSize = 25.sp,
                fontWeight = FontWeight(500)
            )
            BoxedTextInput(
                value = password.map { '*' }.joinToString(""),
                length = 6,
                onValueChange = { newPassword -> password = newPassword
                    chengedPasswordlength ++
                    if (chengedPasswordlength == password.length)
                        maskedPassword += password[password.length - 1] else if(maskedPassword.length > password.length) {chengedPasswordlength -= 2
                        maskedPassword = maskedPassword.dropLast(1)}
                },
                Modifier.padding(top = 60.dp),
                textStyle = TextStyle(fontSize = 76.sp),
                textBorderShape = CircleShape,
                filledTextBorderColor = Color(0xFFFA8F2D),
                emptyTextBorderColor = Color(0xFFFA8F2D),
                textArrangement = Arrangement.spacedBy(8.dp),
                keyboardOptions = KeyboardOptions(
                    autoCorrect = false,
                    keyboardType = KeyboardType.NumberPassword
                ),
            )
            Button(
                onClick = {if(maskedPassword== MySharedPreferences.getAdminPassword(context = context)) onAdminClicked() else  error = true},
                Modifier
                    .padding(top = 93.dp)
                    .size(532.dp, 71.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonColors(
                    Color(0xFFFA8F2D),
                    Color(0xFFFFFFFF),
                    Color(0xFFFA8F2D),
                    Color(0xFFFA8F2D)
                ),
            ) {

                Text(
                    "Verify",
                    fontSize = 29.sp,
                    fontWeight = FontWeight(500)
                )
            }
        }
        Text(
            stringResource(R.string.app_name).uppercase(Locale.ROOT),
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 31.dp),
            color = Color(0xFFABABAB),
            fontSize = 21.sp,
            fontWeight = FontWeight(400),
            letterSpacing = 2.sp
        )
    }
}

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun LoginAdminPreview() {
    AtiselTheme {
        LoginAdminScreen()
    }
}
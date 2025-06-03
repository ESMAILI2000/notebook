package com.medatisco.atisel.ui.view.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.TextClock
import android_serialport_api.SerialPort
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds


@SuppressLint("ResourceType", "CoroutineCreationDuringComposition")
@Composable
fun HomeScreen(
    onSettingClicked: () -> Unit = {},
    onTreatmentClicked: () -> Unit = {},
    onPatientsClicked: () -> Unit = {},
    onPasswordClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }
    MySharedPreferences.setPatientId(context, 0 )
    MySharedPreferences.setDurationOfWork(context, 0 )
    MySharedPreferences.setStartTime(context, 0 )
    MySharedPreferences.setEndTime(context, 0 )
    MySharedPreferences.setFacial(context, false )
    MySharedPreferences.setRejuvenation(context, false )
    MySharedPreferences.setBodyMassage(context, false )
    var screenBrightnesslevel by remember { mutableStateOf(0) }
    var volumestatus by remember { mutableStateOf<Boolean>(true) }

    val imageSourceVolume = if (volumestatus) R.drawable.volume_high_icon else R.drawable.volume_off_icon
    val imageSourceScreenBrightness = if (screenBrightnesslevel == 0) R.drawable.brightness_low_icon else if (screenBrightnesslevel==1) R.drawable.brightness_medium_icon else R.drawable.brightness_high_icon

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
        Image(
            painterResource(R.drawable.logo),
            stringResource(R.string.app_name),
            Modifier
                .size(204.dp, 111.dp)
                .padding(start = 50.dp, top = 16.dp)
        )
        Text(
           text = MySharedPreferences.getName(context).toString(),
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFF363636),
            fontSize = 21.sp,
            fontWeight = FontWeight(500)
        )
        AndroidView(
            { context ->
                TextClock(context).apply {
                    format12Hour = "EEEE, MMM/d/yyyy\nhh:mm a"
                    format24Hour = "EEEE, MMM/d/yyyy\nhh:mm a"
                    setTextColor(Color(0xFF363636).toArgb())
                    textSize = 21f
                }
            },
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 26.dp, end = 46.dp)
        )
        Image(
            painterResource(R.drawable.home_background),
            stringResource(R.string.app_name),
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
        )
        Image(
            painterResource(R.drawable.home_image),
            stringResource(R.string.app_name),
            Modifier
                .size(424.dp, 546.dp)
                .align(Alignment.CenterStart)
                .offset((-424 / 2 + 200).dp, (-10).dp)
                .scale(0.97f, -0.97f)
                .rotate(128.15f)
        )
        Button(
            onClick = {
                onTreatmentClicked()
            },
            Modifier
                .align(Alignment.CenterStart)
                .offset(647.dp, (-208).dp)
                .size(130.dp),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFFFFFF),
                Color.Transparent,
                Color(0xFFFFFFFF)
            )
        ) {
            Column(
                Modifier
                    .padding(start = 0.dp),
                Arrangement.Center,
                Alignment.CenterHorizontally,
            ) {
                Image(
                    painterResource(R.drawable.treatment_icon),
                    "Treatment",
                    Modifier
                        .size(92.dp, 61.dp)
                )
                Text(
                    "Treatment",
                    Modifier.padding(top = 10.dp),
                    color = Color(0xFF363636),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400)
                )
            }
        }

        Button(
            onClick = {
                onPatientsClicked()
            },
            Modifier
                .align(Alignment.CenterStart)
                .offset(787.dp, (-2).dp)
                .size(130.dp),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFFFFFF),
                Color.Transparent,
                Color(0xFFFFFFFF)
            )
        ) {
            Column(
                Modifier
                    .padding(start = 0.dp),
                Arrangement.Center,
                Alignment.CenterHorizontally
            ) {
                Image(
                    painterResource(R.drawable.patients_icon),
                    "Patients",
                    Modifier
                        .size(60.dp)
                )
                Text(
                    "Patients",
                    Modifier.padding(top = 10.dp),
                    color = Color(0xFF363636),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400)
                )
            }
        }

        Button(
            onClick = {
                onSettingClicked()
            },
            Modifier
                .align(Alignment.CenterStart)
                .offset(650.dp, 208.dp)
                .size(130.dp),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFFFFFF),
                Color.Transparent,
                Color(0xFFFFFFFF)
            )
        ) {
            Column(
                Modifier
                    .padding(start = 0.dp),
                Arrangement.Center,
                Alignment.CenterHorizontally,
            ) {
                Image(
                    painterResource(R.drawable.settings_icon),
                    "Settings",
                    Modifier
                        .size(60.dp)
                )
                Text(
                    "Settings",
                    Modifier.padding(top = 10.dp),
                    color = Color(0xFF363636),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400)
                )
            }
        }

        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 46.dp)
                .size(35.dp, 356.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(Color(0xFFFA8F2D)),
            Arrangement.SpaceEvenly,
            Alignment.CenterHorizontally
        ) {

                Image(
                    painterResource(imageSourceVolume),
                    "Volume High",
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures {
                                if (volumestatus){
                                    volumestatus = false
                                }else {
                                    volumestatus = true
                                }
                                }
                            }
                )

                Image(
                    painterResource(imageSourceScreenBrightness),
                    "Brightness Medium",
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures {
                                if (screenBrightnesslevel == 2) {
                                    setScreenBrightness(context, 100)
                                    screenBrightnesslevel = 0
                                }else if (screenBrightnesslevel == 0) {
                                    setScreenBrightness(context, 150)
                                    screenBrightnesslevel = 1
                                }else if (screenBrightnesslevel == 1) {
                                    setScreenBrightness(context, 200)
                                    screenBrightnesslevel = 2
                                }
                            }
                        }
                )
                Image(
                    painterResource(R.drawable.lock_icon),
                    "Lock",
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures {
                            onPasswordClicked()
                            }
                        }
                )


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

fun setScreenBrightness(context: Context, brightness: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        if (!Settings.System.canWrite(context)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            context.startActivity(intent)
            return
        }
    }
    val contentResolver = context.contentResolver
    Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, brightness)

}
// fun onDataRecived (inputStream:InputStream):Int{
//     val buffer = ByteArray(1024)
//     val input1 = inputStream.read(buffer)
//     val input = buffer.copyOfRange(0, input1)
//     if (input.isEmpty()) {
//         // Handle empty input
//     } else if (input.size == 2 && sentAcknowledges.containsKey(input[1])) {
//         sentAcknowledges[input[1]] = true
//     } else if (input[3] == generateAcknowledgeByte(input[1], input[2])) {
//
//         send(0xfe.toByte(), input[3])
//         when (input[1].toUByte().toInt()) {
//             18 -> {
//
//                 if (input[2].toInt()==1){
//                    return 1
//                 }
//             }
//         }
//     }
//     return 0
// }

//private val sentAcknowledges = mutableMapOf<Byte, Boolean>()
//
//private fun generateAcknowledgeByte(register: Byte, value: Byte) = (register xor value) and 0x7f
@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun HomePreview() {
    AtiselTheme {
        HomeScreen()
    }
}
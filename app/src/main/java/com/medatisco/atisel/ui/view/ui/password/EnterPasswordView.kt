package com.medatisco.atisel.ui.view.ui.password

import android.annotation.SuppressLint
import android_serialport_api.SerialPort
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.input.pointer.pointerInput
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

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun EnterPasswordScreen(
    onHomeClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    var password by rememberSaveable { mutableStateOf("") }
    var chengedPasswordlength by rememberSaveable { mutableStateOf(0) }
    var maskedPassword by rememberSaveable { mutableStateOf("") }
    var randomPassword by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    var error by rememberSaveable { mutableStateOf(false) }
    var uiredy by rememberSaveable { mutableStateOf(true) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    if(uiredy){
        send(0,1)
        uiredy = false
    }

    val ForgetPasswords = listOf(
        Pair("342860", "578084"),
        Pair("346716", "529243"),
        Pair("923511", "534749"),
        Pair("962828", "254378"),
        Pair("937206", "077446"),
        Pair("297407", "259050"),
        Pair("320737", "597173"),
        Pair("403901", "877645"),
        Pair("789403", "658266"),
        Pair("545745", "451592"),
        Pair("599279", "811042"),
        Pair("308111", "354385"),
        Pair("461395", "146000"),
        Pair("445807", "066319"),
        Pair("270474", "971855"),
        Pair("240018", "096423"),
        Pair("037149", "509900"),
        Pair("002647", "614179"),
        Pair("510863", "016431"),
        Pair("586412", "606802"),
        Pair("960254", "049196"),
        Pair("673670", "713391"),
        Pair("359480", "092105"),
        Pair("431639", "184583"),
        Pair("543917", "269443"),
        Pair("673687", "666113"),
        Pair("296158", "605067"),
        Pair("156703", "131875"),
        Pair("712248", "238543"),
        Pair("551173", "399723"),
        Pair("567894", "236997"),
        Pair("447031", "921589"),
        Pair("004690", "701227"),
        Pair("793770", "262405"),
        Pair("994666", "268894"),
        Pair("295891", "303790"),
        Pair("927298", "026235"),
        Pair("946110", "561982"),
        Pair("380426", "477500"),
        Pair("782799", "287100"),
        Pair("809838", "821166"),
        Pair("430856", "179373"),
        Pair("472403", "811253"),
        Pair("683678", "595261"),
        Pair("989125", "193075"),
        Pair("418360", "971242"),
        Pair("574558", "012943"),
        Pair("426964", "145664"),
        Pair("796388", "281055"),
        Pair("411229", "885976"),
        Pair("300988", "037471"),
        Pair("247060", "288790"),
        Pair("646777", "533704"),
        Pair("811601", "379474"),
        Pair("581122", "395325"),
        Pair("813657", "867050"),
        Pair("893102", "146804"),
        Pair("016210", "105823"),
        Pair("466602", "427220"),
        Pair("801583", "873128"),
        Pair("066258", "306221"),
        Pair("547771", "873465"),
        Pair("762386", "058479"),
        Pair("391411", "506612"),
        Pair("318601", "649648"),
        Pair("771291", "011958"),
        Pair("540664", "363742"),
        Pair("289544", "447142"),
        Pair("012024", "145454"),
        Pair("119804", "457974"),
        Pair("642621", "952467"),
        Pair("810006", "472900"),
        Pair("434189", "918042"),
        Pair("034313", "083378"),
        Pair("163793", "674030"),
        Pair("577780", "468290"),
        Pair("687350", "607200"),
        Pair("450552", "220457"),
        Pair("537324", "098214"),
        Pair("830598", "817784"),
        Pair("811283", "992451"),
        Pair("693821", "017065"),
        Pair("281391", "182975"),
        Pair("443542", "557611"),
        Pair("989233", "889463"),
        Pair("912429", "444589"),
        Pair("703884", "070574"),
        Pair("964033", "608573"),
        Pair("982226", "117491"),
        Pair("906202", "621449"),
        Pair("794147", "032519"),
        Pair("440774", "527484"),
        Pair("383818", "949960"),
        Pair("391916", "073079"),
        Pair("710207", "838116"),
        Pair("098151", "440855"),
        Pair("210028", "637925"),
        Pair("000304", "505316"),
        Pair("329431", "350038"),
        Pair("775104", "630914")
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }

    Box(modifier.fillMaxSize()) {
        if (shuttDownDialog == 1) {
            onDialogClicked()
            Dialog(
                onDismissRequest = { /*TODO*/ },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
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
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 31.dp)
                    .size(797.dp, 62.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFF2106)),
                Alignment.Center
            ) {
                Text(
                    "Your password is incorrect",
                    color = Color(0xFFFFFFFF),
                    fontSize = 28.sp,
                    fontWeight = FontWeight(400)
                )
            }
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
            Text(
                "Forget password!",
                Modifier.padding(top = 13.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            val forgetPassword = ForgetPasswords.random()
                            MySharedPreferences.setPassword(context, forgetPassword.second)
                            randomPassword = forgetPassword.first
                        }
                    },
                color = Color(0xFFFA8F2D),
                fontSize = 20.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                randomPassword,
                Modifier.padding(top = 13.dp),
                color = Color(0xFFFA8F2D),
                fontSize = 20.sp,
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
                textBorderShape = CircleShape,
                textArrangement = Arrangement.spacedBy(8.dp),
                textStyle = TextStyle(fontSize = 76.sp),
                emptyTextBorderColor = Color(0xFFFA8F2D),
                filledTextBorderColor = Color(0xFFFA8F2D),
                keyboardOptions = KeyboardOptions(
                    autoCorrect = false,
                    keyboardType = KeyboardType.NumberPassword
                ),
            )
            Button(
                onClick = {
                    if(maskedPassword== MySharedPreferences.getPassword(context = context)) {onHomeClicked()} else { error = true
                    chengedPasswordlength = 0
                    maskedPassword = ""
                    password = ""
                    }
                          },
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
fun EnterPasswordPreview() {
    AtiselTheme {
        EnterPasswordScreen()
    }
}
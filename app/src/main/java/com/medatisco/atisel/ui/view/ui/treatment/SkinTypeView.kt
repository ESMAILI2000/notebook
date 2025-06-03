package com.medatisco.atisel.ui.view.ui.treatment

import android.annotation.SuppressLint
import android_serialport_api.SerialPort
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.custom_view.CircularStepper
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.experimental.and
import kotlin.experimental.xor
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun SkinTypeScreen(
    skinType: SkinType,
    onThereautyModesClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val skinType = skinType
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var isRecived by rememberSaveable { mutableStateOf(true) }
    var isSendDefultValue by rememberSaveable { mutableStateOf(false) } // مقدار آی آر و آر اف در هنگام ورود به صفحه ارسال بشه
    var isLeftHandPieceAttached  by rememberSaveable { mutableStateOf(0) }
    var isRightHandPieceAttached by rememberSaveable { mutableStateOf(0) }
    var hours by rememberSaveable { mutableStateOf(0) }
    var minutes by rememberSaveable { mutableStateOf(0) }
    var seconds by rememberSaveable { mutableStateOf(0) }
    var pedal by rememberSaveable { mutableStateOf(0) }
    var rfValue by rememberSaveable { mutableFloatStateOf(skinType.rfValue) }
    var irValue by rememberSaveable { mutableStateOf(skinType.irValue) }
    var isIntensityOn by rememberSaveable { mutableStateOf(true) }
    var startTime by rememberSaveable { mutableStateOf(MySharedPreferences.getStartTime(context)) }
    var endTime by rememberSaveable { mutableStateOf<Long>(0) }
    var durationWork by rememberSaveable { mutableStateOf(MySharedPreferences.getDurationOfWork(context)) }
    var totalShots by rememberSaveable { mutableStateOf(MySharedPreferences.getTotalShots(context)) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    if (isSendDefultValue){
        val rf = rfValue.toInt()/10
        send(3,rf.toByte()) //set rf
        LaunchedEffect(key1 = true) {
            delay(500)
            val ir = if (irValue == IntensityMode.Medium) 2 else if (irValue == IntensityMode.High) 3 else 1
            send(4,ir.toByte()) // set ir
            isSendDefultValue = false
        }

    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            isLeftHandPieceAttached = MySharedPreferences.getLeftHand(context)
            isRightHandPieceAttached = MySharedPreferences.getRightHand(context)
            pedal = MySharedPreferences.getTreatmentTimer(context)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }


    if (!isRunning){
        val unixTimeMillis = System.currentTimeMillis()
        endTime = unixTimeMillis / 1000
    }

    if (isRunning){
        if (pedal != 0 ){
            val rf = rfValue.toInt()/10
            send(3,rf.toByte()) //set rf
            val ir = if (irValue == IntensityMode.Medium) 2 else if (irValue == IntensityMode.High) 3 else 1
           if (isIntensityOn == true){
               send(4,ir.toByte()) // set ir
           }
            LaunchedEffect(Unit) {
                while (hours != 59){
                    while (minutes != 60){
                        while(seconds != 60) {
                            delay(1.seconds)
                            seconds++
                            durationWork++
                            totalShots++
                        }
                        minutes++
                        seconds=0
                    }
                    hours++
                    minutes=0
                }
            }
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
        Box(
            Modifier
                .size(233.dp)
                .offset((-76).dp, (-36).dp)
                .clip(CircleShape)
                .background(Color(0xFFE8E8E8))
        )
        Image(
            painter = painterResource(skinType.imageId),
            contentDescription = skinType.title,
            Modifier
                .padding(start = 8.dp, top = 86.dp)
                .size(114.dp, 89.dp)
        )
        if (!isRunning) {
            Button(
                onClick ={
                    MySharedPreferences.setDurationOfWork(context,durationWork)
                    MySharedPreferences.setStartTime(context,startTime)
                    if (seconds != 0 || minutes != 0 || hours != 0){
                        MySharedPreferences.setEndTime(context,endTime)
                        if (skinType.equals(SkinType.BodyMassage)){
                            MySharedPreferences.setBodyMassage(context,true)
                        } else if (skinType.equals(SkinType.Facial)){
                            MySharedPreferences.setFacial(context,true)
                        }else if (skinType.equals(SkinType.Rejuvenation)){
                            MySharedPreferences.setRejuvenation(context,true)
                        }
                    }
                    MySharedPreferences.setTotalShots(context,totalShots)
                    onThereautyModesClicked()
                } ,
                contentPadding = PaddingValues(24.dp),
                colors = ButtonColors(
                    Color.Transparent,
                    Color(0xFFFFFFFF),
                    Color.Transparent,
                    Color(0xFFFFFFFF)
                )
            ) {
                Image(
                    painterResource(R.drawable.undo_icon),
                    "Back"
                )
            }
        }
        Column(
            Modifier
                .padding(top = 31.dp)
                .width(410.dp)
                .align(Alignment.TopCenter),
            Arrangement.spacedBy(13.dp),
            Alignment.CenterHorizontally
        ) {
            Text(
                skinType.title,
                color = Color(0xFFFA8F2D),
                fontSize = 39.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                buildAnnotatedString {
                    append("The default RF and IR is set, change the ")
                    withStyle(
                        SpanStyle(
                            Color(0xFFFA8F2D)
                        )
                    ) {
                        append("RF 0-100 %")
                    }
                    append(" and IR ")
                    withStyle(
                        SpanStyle(
                            Color(0xFFFA8F2D)
                        )
                    ) {
                        append("(Week-Medium-Strong)")
                    }
                    append(" proportional to patient skin type")
                },
                style = TextStyle(
                    color = Color(0xFFABABAB),
                    fontSize = 17.sp,
                    fontWeight = FontWeight(400),
                    textAlign = TextAlign.Center
                )
            )
        }
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 41.dp, end = 24.dp)
        ) {
            Column {
                Image(
                    painterResource(R.drawable.hand_piece),
                    contentDescription = "Left",
                    Modifier
                        .scale(-1f, 1f)
                        .size(70.dp, 50.dp),
                    colorFilter = ColorFilter.tint(
                        Color(0xFFBDBDBD),
                        if (isLeftHandPieceAttached == 1) BlendMode.DstIn
                        else BlendMode.SrcIn
                    )
                )
                Text(
                    "L",
                    Modifier
                        .padding(start = 16.dp)
                        .size(15.dp)
                        .background(Color(0xFFE8E8E8), CircleShape)
                        .wrapContentSize(unbounded = true),
                    color =
                    if (isLeftHandPieceAttached == 1) Color(0xFFFA8F2D)
                    else Color(0xFFCCCCCC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight(600),
                )
            }
            Column {
                Image(
                    painterResource(R.drawable.hand_piece),
                    contentDescription = "Left",
                    Modifier
                        .padding(start = 8.dp)
                        .size(70.dp, 50.dp),
                    colorFilter = ColorFilter.tint(
                        Color(0xFFBDBDBD),
                        if (isRightHandPieceAttached == 1) BlendMode.DstIn
                        else BlendMode.SrcIn
                    )
                )
                Text(
                    "R",
                    Modifier
                        .align(Alignment.End)
                        .padding(end = 16.dp)
                        .size(15.dp)
                        .background(Color(0xFFE8E8E8), CircleShape)
                        .wrapContentSize(unbounded = true),
                    color =
                    if (isRightHandPieceAttached == 1) Color(0xFFFA8F2D)
                    else Color(0xFFCCCCCC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight(600),
                )
            }
        }
        if (isRunning) {
            Column(
                Modifier.align(Alignment.Center),
                Arrangement.spacedBy(20.dp),
                Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        isRecived = true
                        isRunning = false
                        send(1,0.toByte())
                        MySharedPreferences.setTreatmentTimer(context,0)
                    },
                    Modifier
                        .size(200.dp, 73.dp)
                        .border(1.dp, Color(0xFFFA8F2D), RoundedCornerShape(10.dp)),
                    colors = ButtonColors(
                        Color.Transparent,
                        Color.Black,
                        Color.Transparent,
                        Color.Black
                    )
                ) {
                    Text(
                        "Pause",
                        Modifier.padding(5.dp),
                        fontSize = 28.sp,
                        fontWeight = FontWeight(500)
                    )
                    Image(
                        painterResource(R.drawable.pause_icon),
                        contentDescription = "Pause"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Image(
                        painterResource(R.drawable.information_circle_icon),
                        contentDescription = "Pause"
                    )
                    Text(
                        buildAnnotatedString {
                            append("Press the ")
                            withStyle(
                                SpanStyle(
                                    Color(0xFFFA8F2D)
                                )
                            ) {
                                append("pedal")
                            }
                            append(" once to start\n and stop the treatment")
                        },
                        style = TextStyle(
                            color = Color(0xFF363636),
                            fontSize = 15.sp,
                            fontWeight = FontWeight(400),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        } else {
            Button(
                onClick = { isRunning = true
                    if (startTime==0L){
                        val unixTimeMillis = System.currentTimeMillis()
                        startTime = unixTimeMillis / 1000
                    }
                    send(1,1.toByte()) //start treatment
                },
                Modifier
                    .align(Alignment.Center)
                    .size(200.dp, 73.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonColors(
                    Color(0xFFFA8F2D),
                    Color.White,
                    Color(0xFFB0B0B0),
                    Color.White
                )
            ) {
                Text(
                    "Start",
                    fontSize = 28.sp,
                    fontWeight = FontWeight(600)
                )
            }
        }
        CircularStepper(
            onUpClick = {
                rfValue += 10
                var rf = rfValue.toInt()/10
                send(3,rf.toByte())
            },
            onDownClick = {
                rfValue -= 10
                var rf = rfValue.toInt()/10
                send(3,rf.toByte())
            },
            Modifier
                .align(Alignment.CenterStart)
                .offset(24.dp, 50.dp)
                .size(386.dp),
            currentValue = rfValue,
            title = "power",
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset((-24).dp, 50.dp)
                .size(386.dp)
                .border(20.dp, Color(0x80FA8F2D), CircleShape)
        ) {
            Column(
                Modifier
                    .align(Alignment.Center)
                    .pointerInput(isIntensityOn) {
                        detectTapGestures {
                            isIntensityOn = !isIntensityOn
                            if (isIntensityOn == false) {
                                send(4, 4.toByte())
                            } else {
                                isSendDefultValue = true
                            }
                        }
                    },
                Arrangement.spacedBy(23.dp),
                Alignment.CenterHorizontally
            ) {
                Text(
                    "Intensity",
                    color = Color(0xFF363636),
                    fontSize = 29.sp,
                    fontWeight = FontWeight(500)
                )
                Box(
                    Modifier
                        .size(75.dp, 35.dp)
                        .background(
                            if (isIntensityOn) Color(0xFFFA8F2D) else Color(0xFFE4E4E4),
                            RoundedCornerShape(25.dp)
                        )
                        .padding(5.dp)
                ) {
                    Box(
                        Modifier
                            .size(25.dp)
                            .background(Color.White, CircleShape)
                            .align(if (isIntensityOn) Alignment.CenterEnd else Alignment.CenterStart)
                    )
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(-(24 + 386 / 2 - 64 / 2).dp, (50 + 386 / 2 - 10).dp)
                .size(64.dp)
                .pointerInput(isIntensityOn) {
                    detectTapGestures {
                        irValue = IntensityMode.Weak
                        if (isIntensityOn == true) {
                            send(4, 1.toByte())
                        }
                    }
                }
                .border(3.dp, Color(0xFFFA8F2D), CircleShape)
                .background(
                    if (irValue == IntensityMode.Weak) Color(0xFFFFDBBA)
                    else Color.White,
                    CircleShape
                )
                .padding(8.dp)
                .background(
                    if (irValue == IntensityMode.Weak) Color(0xFFFA8F2D)
                    else Color.White,
                    CircleShape
                )
        ) {
            Text(
                "Weak",
                Modifier
                    .align(Alignment.BottomStart)
                    .offset((-58).dp, 30.dp)
                    .wrapContentSize(unbounded = true),
                color = Color(0xFF363636),
                fontSize = 21.sp,
                fontWeight = FontWeight(500),
            )
        }
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(-(24 + 386 - 64 / 2 - 10).dp, 50.dp)
                .size(64.dp)
                .pointerInput(isIntensityOn) {
                    detectTapGestures {
                        irValue = IntensityMode.Medium
                        if (isIntensityOn == true) {
                            send(4, 2.toByte())
                        }
                    }
                }
                .border(3.dp, Color(0xFFFA8F2D), CircleShape)
                .background(
                    if (irValue == IntensityMode.Medium) Color(0xFFFFDBBA)
                    else Color.White,
                    CircleShape
                )
                .padding(8.dp)
                .background(
                    if (irValue == IntensityMode.Medium) Color(0xFFFA8F2D)
                    else Color.White,
                    CircleShape
                )
        ) {
            Text(
                "Medium",
                Modifier
                    .align(Alignment.BottomStart)
                    .offset((-58).dp, 30.dp)
                    .wrapContentSize(unbounded = true),
                color = Color(0xFF363636),
                fontSize = 21.sp,
                fontWeight = FontWeight(500),
            )
        }
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(-(24 + 386 / 2 - 64 / 2).dp, (50 - 386 / 2 + 10).dp)
                .size(64.dp)
                .pointerInput(isIntensityOn) {
                    detectTapGestures {
                        irValue = IntensityMode.High
                        if (isIntensityOn == true) {
                            send(4, 3.toByte())
                        }
                    }
                }
                .border(3.dp, Color(0xFFFA8F2D), CircleShape)
                .background(
                    if (irValue == IntensityMode.High) Color(0xFFFFDBBA)
                    else Color.White,
                    CircleShape
                )
                .padding(8.dp)
                .background(
                    if (irValue == IntensityMode.High) Color(0xFFFA8F2D)
                    else Color.White,
                    CircleShape
                )
        ) {
            Text(
                "Strong",
                Modifier
                    .align(Alignment.TopStart)
                    .offset((-58).dp, (-30).dp)
                    .wrapContentSize(unbounded = true),
                color = Color(0xFF363636),
                fontSize = 21.sp,
                fontWeight = FontWeight(500),
            )
        }
        Text(
            "RF",
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 187.dp, bottom = 37.dp)
                .size(60.dp)
                .background(Color(0x36FA8F2D), CircleShape)
                .wrapContentSize(),
            color = Color(0xFF363636),
            fontSize = 23.sp,
            fontWeight = FontWeight(500),
        )
        Text(
            "IR",
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 187.dp, bottom = 37.dp)
                .size(60.dp)
                .background(Color(0x36FA8F2D), CircleShape)
                .wrapContentSize(),
            color = Color(0xFF363636),
            fontSize = 23.sp,
            fontWeight = FontWeight(500),
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp),
            Arrangement.spacedBy(8.dp),
            Alignment.CenterHorizontally
        ) {
            Text(
                "Time to start work:",
                color = Color(0xFF363636),
                fontSize = 16.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds),
                color = Color(0xFF363636),
                fontSize = 48.sp,
                fontWeight = FontWeight(500)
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

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun SkinTypePreview() {
    AtiselTheme {
        SkinTypeScreen(SkinType.Facial)
    }
}
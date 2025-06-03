package com.medatisco.atisel.ui.view.ui.kiosk_mode

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.data.Appointment
import com.medatisco.atisel.ui.data.Patient
import com.medatisco.atisel.ui.data.WorkArea
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Date
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AdminScreen(
    onSettingClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onStopKioskModeClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var serialNumber by rememberSaveable { mutableStateOf("") }
    var errorDeativate by rememberSaveable { mutableStateOf(false) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val shots = MySharedPreferences.getTotalShots(context)
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class, Appointment ::class, WorkArea ::class))
    val realm = Realm.open(configuration)
    val allAppointment = realm.query<Appointment>().find()
    val allPatient = realm.query<Patient>().find()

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
        Button(
            onClick ={
                MySharedPreferences.setSerialNumber(context,serialNumber)
                onSettingClicked()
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
                "Back",

                )
        }
        Text(
            "Administrator",
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 40.sp,
            fontWeight = FontWeight(500)
        )
            Box(
                Modifier
                    .align(Alignment.Center)
                    .padding(top = 100.dp, start = 15.dp)
                    .size(1100.dp, 500.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
                    Column (
                        modifier
                            .padding(start = 24.dp , top = 24.dp),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Total patients saved",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Text(
                            allPatient.size.toString(),
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                Column (
                    modifier
                        .padding(start = 24.dp , top = 124.dp),
                    Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Total appointments saved for patients",
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFF363636),
                        fontSize = 25.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                    Text(
                        allAppointment.size.toString(),
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 18.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                }
                Column (
                    modifier
                        .padding(start = 24.dp , top = 224.dp),
                    Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Total working time saved for patients",
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFF363636),
                        fontSize = 25.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                    Text(
                        allAppointment.sumOf { it.duration_of_work }.toString(),
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 18.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                }
                Column (
                    modifier
                        .padding(start = 24.dp , top = 324.dp),
                    Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "The total time of treatment",
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFF363636),
                        fontSize = 25.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                    Row () {
                        AnimatedVisibility(
                            visible = if (shots > 3600 ) true else false
                        ){
                            Row {
                                Text(
                                    text =  (shots/3600).toString(),
                                    color = Color(0xFFABABAB),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight(500)
                                )
                                Text(
                                    text = " h",
                                    modifier
                                        .padding(start = 0.dp),
                                    color = Color(0xFFABABAB),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight(500)
                                )
                            }

                        }
                        AnimatedVisibility(
                            visible = if (shots > 60 ) true else false
                        ){
                            Row {
                                Text(
                                    text =  (shots/60).toString(),
                                    color = Color(0xFFABABAB),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight(500)
                                )
                                Text(
                                    text = " min",
                                    modifier
                                        .padding(start = 0.dp),
                                    color = Color(0xFFABABAB),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight(500)
                                )
                            }

                        }
                        AnimatedVisibility(
                            visible = true
                        ) {
                         Row {
                             Text(
                                 text = if (shots>=60) (shots % 60).toString() else shots.toString(),
                                 color = Color(0xFFABABAB),
                                 fontSize = 19.sp,
                                 fontWeight = FontWeight(500)
                             )
                             Text(
                                 text = " second",
                                 modifier
                                     .padding(start = 0.dp),
                                 color = Color(0xFFABABAB),
                                 fontSize = 19.sp,
                                 fontWeight = FontWeight(500)
                             )
                         }
                        }

                    }
                }
                if(errorDeativate){
                    Box(
                        Modifier
                            .padding(start = 650.dp , top = 54.dp)
                            .size(432.dp, 52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF21B028)),
                        Alignment.Center
                    ) {
                        Text(
                            "Deativate saved successfully",
                            color = Color(0xFFFFFFFF),
                            fontSize = 28.sp,
                            fontWeight = FontWeight(400)
                        )
                    }
                }
                Text(
                    "Serial number",
                    Modifier

                        .padding(start = 650.dp , top = 124.dp),
                    color = Color(0xFF363636),
                    fontSize = 25.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )
                TextField(
                    value = serialNumber,
                    onValueChange = { newName -> serialNumber = newName },
                    Modifier
                        .padding(start = 650.dp, top = 174.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color(0xFFFFFFFF))
                        .size(432.dp, 71.dp),
                    textStyle = TextStyle(
                        fontSize = 21.sp,
                        fontWeight = FontWeight(400)),
                    singleLine = true
                )
            }
            Scaffold(
                Modifier
                    .padding(start = 750.dp, top = 474.dp)
                    .background(Color(0xFFF4F4F4))
                    .size(432.dp, 71.dp),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) {
                Button(
                    onClick ={
                        onStopKioskModeClicked()
                        MySharedPreferences.setOffKioskMode(context,false)
                            scope.launch {
                                snackbarHostState.showSnackbar("Stop kiosk mode successfully")
                            }
                    },
                    Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color(0xFFFA8F2D))
                        .size(432.dp, 71.dp),
                    colors = ButtonColors(
                        Color.Transparent,
                        Color(0xFFFA8F2D),
                        Color.Transparent,
                        Color(0x80FA8F2D)
                    )
                ){
                    Text(
                        "Stop kiosk mode",
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFFFFFFFF),
                        fontSize = 29.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                }
            }
//        Scaffold(
//            Modifier
//                .padding(start = 750.dp, top = 574.dp)
//                .background(Color(0xFFF4F4F4))
//                .size(432.dp, 71.dp),
//            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
//        ) {
            Button(
                onClick ={
                    MySharedPreferences.setActivationDate(context, Date())
                    errorDeativate = true
//                        scope.launch {
//                            snackbarHostState.showSnackbar("Deativate saved successfully")
//                        }

                },
                Modifier
                    .padding(start = 750.dp, top = 574.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFFA8F2D))
                    .size(432.dp, 71.dp),
                colors = ButtonColors(
                    Color.Transparent,
                    Color(0xFFFA8F2D),
                    Color.Transparent,
                    Color(0x80FA8F2D)
                )
            ){
                Text(
                    "Deativate",
                    Modifier

                        .padding(start = 0.dp),
                    color = Color(0xFFFFFFFF),
                    fontSize = 29.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )
            }
//        }
    }
}

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun AdminPreview() {
    AtiselTheme {
        AdminScreen()
    }
}
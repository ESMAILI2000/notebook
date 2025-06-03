package com.medatisco.atisel.ui.view.ui.patient

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PatientAppointmentsScreen(
    onPatientsClicked: () -> Unit = {},
    onPatientDetailsClicked: () -> Unit = {},
    onThereautyModesClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    val patientId = MySharedPreferences.getPatientId(context = context)
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class, Appointment ::class, WorkArea ::class))
    val realm = Realm.open(configuration)
    val all = realm.query<Appointment>("patient_id == $0", patientId).find().sortedByDescending  { it.start_time}
    val user = realm.query<Patient>("id == $0", patientId).first().find()
    var idUser by rememberSaveable { mutableStateOf( 0) }
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    val startTime by rememberSaveable { mutableStateOf("") }
    var isBodyMessage by rememberSaveable { mutableStateOf<Boolean>(false) }
    var isFacial by rememberSaveable { mutableStateOf<Boolean>(false) }
    var isRejuvenation by rememberSaveable { mutableStateOf<Boolean>(false) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }
    val unixTimeMillis = System.currentTimeMillis()

        firstName = user?.name?:""
        idUser = user?.id?:0
        lastName = user?.last_name?:""
        fullName = firstName+" "+lastName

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
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterHorizontally
        ) {
            Text(
                "Appointments:",
                color = Color(0xFFFA8F2D),
                fontSize = 40.sp,
                fontWeight = FontWeight(500)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = fullName,
                    color = Color(0xFF363636),
                    fontSize = 25.sp,
                    fontWeight = FontWeight(500)
                )
                Text(
                    "IRF-${DecimalFormat("0000").format(idUser)}",
                    color = Color(0xFFABABAB),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(700)
                )
                Text(
                   text =  startTime,
                    color = Color(0xFFABABAB),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(700)
                )
            }
        }
        Button(
            onClick = {
                onPatientsClicked()
            },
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
        Button(
            onClick = {
                onThereautyModesClicked()
            },
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 31.dp, end = 38.dp)
                .size(164.dp, 51.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonColors(
                Color(0xFFFA8F2D),
                Color.White,
                Color(0xFFB0B0B0),
                Color.White
            )
        ) {
            Text(
                "New session",
                fontSize = 15.sp,
                fontWeight = FontWeight(600)
            )
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 185.dp)
                .size(1204.dp, 484.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFFF4F4F4))
        ) {
            if (all.size != 0){
                LazyRow(
                    modifier
                        .size(725.dp, 110.dp)
                        .fillMaxSize()
                        .padding(start = 76.dp, top = 43.dp),
                    horizontalArrangement = Arrangement.spacedBy(50.dp),

                    ) {
                    items(all.size) { item ->
                        Column(
                            modifier
                                .size(90.dp, 90.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .align(Alignment.TopCenter)
                                .background(
                                    if (item == currentPage) Color(0xFFD9D9D9)
                                    else Color(0xFFF4F4F4)
                                )
                                .fillMaxSize()
                                .clickable { currentPage = item },
                            Arrangement.spacedBy(5.dp)
                        ) {
                            val date = if (all.size !=0) Date(all[item].date * 1000) else Date(unixTimeMillis)
                            val formatter = SimpleDateFormat("MMMM")
                            Text(text = formatter.format(date),
                                Modifier
                                    .alpha(1f)
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 5.dp),
                                color = Color(0xFF363636),
                                fontSize = 22.sp,
                                fontWeight = FontWeight(500)
                            )
                            val day =  SimpleDateFormat("dd")
                            Text(text = day.format(date),
                                Modifier.align(Alignment.CenterHorizontally),
                                color = Color(0xFF363636),
                                fontSize = 22.sp,
                                fontWeight = FontWeight(500)
                            )
                        }
                    }
//                repeat(10){index ->


//                }
                }
            }

            Button(
                onClick = {
                    onPatientDetailsClicked()
                },
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 46.dp, end = 35.dp)
                    .size(164.dp, 51.dp)
                    .border(1.dp, Color(0xFFFA8F2D), RoundedCornerShape(15.dp)),
                colors = ButtonColors(
                    Color.Transparent,
                    Color(0xFFFFFFFF),
                    Color.Transparent,
                    Color(0xFFFFFFFF)
                ),
                contentPadding = PaddingValues(0.dp, 0.dp)
            ) {
                Text(
                    "Patient details",
                    Modifier.padding(end = 13.dp),
                    color = Color(0xFF363636),
                    fontSize = 15.sp,
                    fontWeight = FontWeight(500)
                )
                Icon(
                    painterResource(R.drawable.arrow_icon),
                     "details",
                    modifier
                        .size(22.dp,22.dp),
                    Color(0xFF363636)
                )
            }
            val date3 = if (all.size != 0) Date(all[currentPage].start_time * 1000) else Date(unixTimeMillis)
            val date1 = if (all.size != 0) Date(all[currentPage].end_time * 1000) else Date(unixTimeMillis)
            val formatter = SimpleDateFormat("HH:mm")
            val start = formatter.format(date3)
            val end = formatter.format(date1)
            Text(
                text = "Time:",
                modifier
                    .padding(start = 116.5.dp, top = 210.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Row( modifier
                .padding(start = 116.5.dp, top = 248.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (all.size != 0) start else "",
                    color = Color(0xFFABABAB),
                    fontSize = 19.sp,
                    fontWeight = FontWeight(500)
                )
                Text(
                    text = "-",
                    color = Color(0xFFABABAB),
                    fontSize = 19.sp,
                    fontWeight = FontWeight(500)
                )
                Text(
                    text = if (all.size != 0) end else "",
                    color = Color(0xFFABABAB),
                    fontSize = 19.sp,
                    fontWeight = FontWeight(500)
                )
            }

            Text(
                text = "Duration of work :",
                modifier
                    .padding(start = 116.5.dp, top = 358.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Row (
                modifier
                    .padding(start = 116.5.dp, top = 393.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val duration = if (all.size !=0) all[currentPage].duration_of_work else 0
                AnimatedVisibility(
                    visible = if (duration > 3600 && all.size != 0) true else false
                ){
                    Row {
                        Text(
                            text =  (duration/3600).toString(),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                        Text(
                            text = " h",
                            modifier
                                .padding(vertical = 10.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                    }

                }
                AnimatedVisibility(
                    visible = if (duration > 60 && all.size != 0) true else false
                ){
                    Row {
                        Text(
                            text = (duration/60).toString(),
                            modifier
                                .padding(vertical = 10.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                        Text(
                            text = " min",
                            modifier
                                .padding(vertical = 10.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                    }
                }
                AnimatedVisibility(
                    visible = if (all.size != 0) true else false
                ) {
                    Row {
                        Text(
                            text = if (duration>=60) (duration % 60).toString() else duration.toString(),
                            modifier
                                .padding(vertical = 10.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                        Text(
                            text = " second",
                            modifier
                                .padding(vertical = 10.dp),
                            color = Color(0xFFABABAB),
                            fontSize = 19.sp,
                            fontWeight = FontWeight(500)
                        )
                    }
                }

            }

            Text(
                text = "Date:",
                modifier
                    .padding(start = 489.5.dp, top = 210.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            val date2 = if (all.size != 0) Date(all[currentPage].date * 1000) else Date(unixTimeMillis) // Convert to milliseconds
            val formatter1 = SimpleDateFormat("dd/MMMM/yyyy")
            Text(
                text = if (all.size != 0) formatter1.format(date2) else "",
                modifier
                    .padding(start = 489.5.dp, top = 248.dp),
                color = Color(0xFFABABAB),
                fontSize = 19.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                text = "Worked areas :",
                modifier
                    .padding(start = 794.5.dp, top = 210.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            if (all.size != 0){
                isFacial = all[currentPage].worked_areas?.facial?:false
                isBodyMessage = all[currentPage].worked_areas?.body_massage?:false
                isRejuvenation = all[currentPage].worked_areas?.rejuvenation?:false
            }

            Row(
                modifier
                    .padding(start = 794.5.dp, top = 248.dp),
                Arrangement.spacedBy(20.dp)
            ) {
                AnimatedVisibility(
                    visible = if (isFacial) true else false
                ){
                    Image(
                        painterResource(id = R.drawable.facial),
                        "facila",
                        modifier
                            .align(Alignment.Bottom)
                            .alpha(1f)
                            .size(88.dp, 88.dp)
                    )
                }
                AnimatedVisibility(
                    visible = if (isRejuvenation) true else false
                ){
                    Image(
                        painterResource(id = R.drawable.rejuvenation),
                        "rejuvenation",
                        modifier
                            .align(Alignment.Bottom)
                            .alpha(1f)
                            .size(88.dp, 88.dp)
                    )
                }
                AnimatedVisibility(
                    visible = if (isBodyMessage) true else false
                ){
                    Image(
                        painterResource(id = R.drawable.body_massage),
                        "body_massage",
                        modifier
                            .align(Alignment.Bottom)
                            .alpha(1f)
                            .size(88.dp, 88.dp)
                    )
                }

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
fun PatientAppointmentsPreview() {
    AtiselTheme {
        PatientAppointmentsScreen()
    }
}
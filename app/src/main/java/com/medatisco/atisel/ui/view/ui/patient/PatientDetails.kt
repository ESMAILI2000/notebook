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
import com.medatisco.atisel.ui.view.ui.findUserById
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PatientDetailsScreen(
    onPatientAppointmentsClicked: () -> Unit = {},
    onPatientEditClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    val patientId = MySharedPreferences.getPatientId(context = context)
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class, Appointment ::class, WorkArea ::class))
    val realm = Realm.open(configuration)
    val totalDuration = realm.query<Appointment>("patient_id == $0", patientId).find().sumOf { it.duration_of_work }
    val user = findUserById(realm, patientId)
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    firstName = user?.name?:""
    lastName = user?.last_name?:""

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
                "Patient details:",
                color = Color(0xFFFA8F2D),
                fontSize = 40.sp,
                fontWeight = FontWeight(500)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    firstName+" "+lastName,
                    color = Color(0xFF363636),
                    fontSize = 25.sp,
                    fontWeight = FontWeight(500)
                )
                Text(
                    "(IRF-0001)",
                    color = Color(0xFFABABAB),
                    fontSize = 16.sp,
                    fontWeight = FontWeight(700)
                )
            }
        }
        Button(
            onClick = {
                onPatientAppointmentsClicked()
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
                onPatientEditClicked()
            },
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 31.dp, end = 38.dp),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFFFFFF),
                Color.Transparent,
                Color(0xFFFFFFFF)
            )
        ) {
            Image(
                painterResource(id = R.drawable.edit),
                "New session",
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
            Text(
                text = "User code:",
                modifier
                    .padding(start = 72.dp, top = 112.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                text = "TTF-${DecimalFormat("0000").format(user?.id ?: "")}",
                modifier
                    .padding(start = 112.dp, top = 166.dp),
                color = Color(0xFFABABAB),
                fontSize = 20.sp,
                fontWeight = FontWeight(600)
            )
            Text(
                text = "Total working time:",
                modifier
                    .padding(start = 72.dp, top = 272.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Row (
                modifier
                    .padding(start = 101.dp, top = 326.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val duration = totalDuration
                AnimatedVisibility(
                    visible = if (duration > 3600) true else false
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
                    visible = if (duration > 60) true else false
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
                    visible = true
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
                text = "Name:",
                modifier
                    .padding(start = 477.dp, top = 116.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                text = firstName+" "+lastName,
                modifier
                    .padding(start = 499.dp, top = 170.dp),
                color = Color(0xFFABABAB),
                fontSize = 20.sp,
                fontWeight = FontWeight(600)
            )
            Text(
                text = "Phone number:",
                modifier
                    .padding(start = 477.dp, top = 272.dp),
                color = Color(0xFF363636),
                fontSize = 23.sp,
                fontWeight = FontWeight(500)
            )
            Text(
                text = user?.phone_number ?: "",
                modifier
                    .padding(start = 499.dp, top = 326.dp),
                color = Color(0xFFABABAB),
                fontSize = 20.sp,
                fontWeight = FontWeight(600)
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
fun PatientDetailsPreview() {
    AtiselTheme {
        PatientDetailsScreen()
    }
}
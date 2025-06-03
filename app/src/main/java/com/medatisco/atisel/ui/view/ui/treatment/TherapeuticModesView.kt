package com.medatisco.atisel.ui.view.ui.treatment

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.data.Appointment
import com.medatisco.atisel.ui.data.Patient
import com.medatisco.atisel.ui.data.WorkArea
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.findUserById
import com.medatisco.atisel.ui.view.ui.insertAppointment
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TherapeuticModesScreen(
    onHomeClicked: () -> Unit = {},
    onSkinBodyClicked: () -> Unit = {},
    onSkinRejuvenationClicked: () -> Unit = {},
    onSkinFacialClicked: () -> Unit = {},
    onPatientsClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    onDisDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var finishDialog by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<Patient?>(null) }
    var state by remember { mutableStateOf(1) }
    val pagerState = rememberPagerState(initialPage = 1) { SkinType.entries.size }
    val configuration = RealmConfiguration.create(schema = setOf(Appointment ::class, WorkArea ::class))
    val configuration1 = RealmConfiguration.create(schema = setOf(Patient ::class))
    val realm = Realm.open(configuration)
    val realm1 = Realm.open(configuration1)
    val patientId = MySharedPreferences.getPatientId(context)
    val durationOfWork =  MySharedPreferences.getDurationOfWork(context)
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    val appointment = Appointment()

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }

    if (patientId == 0){
        state = 1
    }else if (durationOfWork == 0){
       user = findUserById(realm1,patientId)
        firstName = user?.name?:""
        lastName = user?.last_name?:""
        state = 2
    }else {
       user = findUserById(realm1,patientId)
        firstName = user?.name?:""
        lastName = user?.last_name?:""
        state = 3
        val all = realm.query<Appointment>().find()
        appointment.apply {
            id = all.size + 1
            patient_id = patientId
            start_time = MySharedPreferences.getStartTime(context)
            end_time = MySharedPreferences.getEndTime(context)
            date = MySharedPreferences.getEndTime(context)
            duration_of_work = durationOfWork
            worked_areas = WorkArea().apply {
                body_massage = MySharedPreferences.isBodyMassage(context)
                facial = MySharedPreferences.isFacial(context)
                rejuvenation = MySharedPreferences.isRejuvenation(context)
            }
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
                                onDisDialogClicked()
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
                                onDisDialogClicked()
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
        if (finishDialog) {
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
                        "Finish work",
                        color = Color(0xFF363636),
                        fontSize = 43.sp,
                        fontWeight = FontWeight(600)
                    )
                    Text(
                        "Are you sure you want to exit?",
                        Modifier.padding(top = 20.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 23.sp,
                        fontWeight = FontWeight(500)
                    )
                    Row(Modifier.padding(top = 60.dp)) {
                        Button(
                            onClick = {
                                insertAppointment(realm,appointment)
                                onHomeClicked()
                                onDisDialogClicked()
                                      } ,
                            Modifier.size(268.dp, 74.dp),
//                                .clickable {
//                                    insertAppointment(realm,appointment)
//                                    onHomeClicked()
//                                },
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
                                finishDialog = false
                                onDisDialogClicked()
                                      },
                            Modifier
                                .padding(start = 20.dp)
                                .size(268.dp, 74.dp)
//                                .clickable {
//                                    finishDialog = false
//                                }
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
        if (state != 3) {
                Button(
                    onClick = onHomeClicked,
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
                        onPatientsClicked()
                    },
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 34.dp, end = 27.dp),
                    contentPadding = PaddingValues(15.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonColors(
                        Color(0xFFFA8F2D),
                        Color.White,
                        Color(0xFFB0B0B0),
                        Color.White
                    )
                ) {
                    Image(
                        painterResource(R.drawable.search_icon),
                        "Search"
                    )
                }
            } else  Button(
                onClick = {finishDialog = true} ,
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 41.dp)
                    .size(181.dp, 54.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonColors(
                    Color(0xFFFA8F2D),
                    Color.White,
                    Color(0xFFB0B0B0),
                    Color.White
                )
            ) {
                Text(
                    "Finish Work",
                    fontSize = 20.sp,
                    fontWeight = FontWeight(600)
                )
            }

        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            Arrangement.spacedBy(13.dp),
            Alignment.CenterHorizontally
        ) {
            Text(
                "Therapeutic modes",
                color = Color(0xFFFA8F2D),
                fontSize = 39.sp,
                fontWeight = FontWeight(500)
            )
            when (state) {
                1 -> ClickableText(
                    buildAnnotatedString {
                        append("Select the ")
                        withStyle(
                            SpanStyle(
                                Color(0xFFFA8F2D),
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("patient")
                        }
                        append(" to continue")
                    },
                    modifier
                        .pointerInput(Unit) {
                            detectTapGestures {
                                onPatientsClicked()
                            }
                        },
                    style = TextStyle(
                        color = Color(0xFFABABAB),
                        fontSize = 20.sp,
                        fontWeight = FontWeight(500)
                    )
                ) {/*TODO*/ }

                2 -> ClickableText(
                    buildAnnotatedString {
                        append("Name of the patient: ")
                        withStyle(
                            SpanStyle(
                                Color(0xFFFA8F2D),
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            if (user != null)
                            append(firstName+" "+lastName)
                        }
                    },
                    style = TextStyle(
                        color = Color(0xFFABABAB),
                        fontSize = 20.sp,
                        fontWeight = FontWeight(500)
                    )
                ) { /*TODO*/ }

                3 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        buildAnnotatedString {
                            append("Name of the patient: ")
                            withStyle(
                                SpanStyle(
                                    Color(0xFFFA8F2D),
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append(firstName+" "+lastName)
                            }
                        },
                        style = TextStyle(
                            color = Color(0xFFABABAB),
                            fontSize = 20.sp,
                            fontWeight = FontWeight(500)
                        )
                    )
                    Text(
                        buildAnnotatedString {
                            append("When you are done, ")
                            withStyle(SpanStyle(Color(0xFFFA8F2D))) {
                                append("press")
                            }
                            append(" the finish button")
                        },
                        modifier
                            .pointerInput(Unit) {
                                detectTapGestures {
                                  finishDialog = true
                                }
                            },
                        style = TextStyle(
                            color = Color(0xFFABABAB),
                            fontSize = 17.sp,
                            fontWeight = FontWeight(500)
                        ),
                    )
                }
            }
        }
        HorizontalPager(
            pagerState,
            Modifier
                .align(Alignment.Center),
//                .size(891.dp,422.dp),
            beyondBoundsPageCount = 3,
            contentPadding = PaddingValues(horizontal = 429.dp)
        ) { page ->
            val item = SkinType.entries[page]
            val offset = pagerState.getOffsetFractionForPage(page)
            val scale = 1f - (offset.absoluteValue * .3f)

            Box(
                Modifier
                    .zIndex(-(page - pagerState.currentPage).absoluteValue * 10f)
                    .graphicsLayer {
                        translationX = size.width * (offset * .25f)

                        alpha = (2f - offset.absoluteValue) / 2f

                        scaleX = scale
                        scaleY = scale
                    },
                Alignment.Center
            ) {
                    Image(
                    painter = painterResource(item.imageId),
                    contentDescription = item.title,
                        Modifier
                            .size(423.dp)
                            .background(Color.White, CircleShape)
                            .border(9.dp, Color(0xFFFFA500), CircleShape)
                            .padding(vertical = 70.dp, horizontal = 30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    if (item.title == "Body Massage") onSkinBodyClicked() else if (item.title == "Facial") onSkinFacialClicked()
                                    else onSkinRejuvenationClicked()
                                }
                            }
                    )
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp)
                .size(71.dp, 23.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(
                            if (pagerState.currentPage == it) 23.dp
                            else 15.dp
                        )
                        .background(
                            if (pagerState.currentPage == it) Color(0xFFFA8F2D)
                            else Color(0xFFD9D9D9)
                        )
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
    device = "spec:width=1280dp,height=800dp", showSystemUi = false
)
@Composable
fun TherapeuticModesPreview() {
    AtiselTheme {
        TherapeuticModesScreen()
    }
}
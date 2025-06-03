package com.medatisco.atisel.ui.view.ui.patient

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.data.Patient

import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.deleteUserById
import com.medatisco.atisel.ui.view.ui.findUserAll
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds


@SuppressLint("SuspiciousIndentation")
@Composable
fun PatientsListScreen(
    onHomeClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onCreatePatientClicked: () -> Unit = {},
    onPatientAppointmentsClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class))
    val realm = Realm.open(configuration)
    var all = findUserAll(realm)
    var pageCount =  all.size/4
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current
    var offset by remember { mutableFloatStateOf(0f) }
    var deleteIndex by remember { mutableIntStateOf(0) }
    var deleteDialog by remember { mutableStateOf(false) }
    var search by rememberSaveable { mutableStateOf("") }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }

    if (search.isEmpty()){

    }else{
        val intNumberOrNull = search.toIntOrNull()
        if (intNumberOrNull != null)
            all = realm.query<Patient>("id == $0 AND is_deleted == false", intNumberOrNull).find()
        else
        all = realm.query<Patient>("name CONTAINS[c] \$0 OR last_name CONTAINS[c] \$0 OR phone_number CONTAINS[c] \$0", search).find()
        all = all.query("is_deleted == false").find()
        pageCount = all.size/4
    }

    if (pageCount*4 < all.size)
        pageCount += 1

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
        if (deleteDialog) {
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
                        "Delete patient",
                        color = Color(0xFF363636),
                        fontSize = 43.sp,
                        fontWeight = FontWeight(600)
                    )
                    Text(
                        "Are you sure about deleting the user?",
                        Modifier.padding(top = 20.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 23.sp,
                        fontWeight = FontWeight(500)
                    )
                    Row(Modifier.padding(top = 60.dp)) {
                        Button(
                            onClick = {
                                deleteUserById(realm,all[currentPage * 4 + deleteIndex].id)
                                deleteDialog = false
                                if (deleteIndex == 0 && currentPage>0) currentPage --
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
                                deleteDialog = false
                                      onDialogClicked()
                                      },
                            Modifier
                                .padding(start = 20.dp)
                                .size(268.dp, 74.dp)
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
        Text(
            "Patients",
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 38.sp,
            fontWeight = FontWeight(500)
        )
        Button(
            onClick = {
                onHomeClicked()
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
                onCreatePatientClicked()
            },
            Modifier.align(Alignment.TopEnd),
            contentPadding = PaddingValues(27.dp),
            colors = ButtonColors(
                Color.Transparent,
                Color(0xFFFFFFFF),
                Color.Transparent,
                Color(0xFFFFFFFF)
            )
        ) {
            Image(
                painterResource(R.drawable.add_patient_icon),
                "Add Patient"
            )
        }
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 123.dp)
                .size(1204.dp, 50.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x80FA8F2D)),
            Arrangement.SpaceEvenly,
            Alignment.CenterVertically
        ) {
            TextField(
                search,
                onValueChange = { search = it },
                Modifier
                    .padding(start = 40.dp)
                    .fillMaxHeight()
                    .weight(1f),
                placeholder = { Text("Name, id, ...") },
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight(400)
                ),
                colors = TextFieldDefaults.colors().copy(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedPlaceholderColor = Color.White,
                    unfocusedPlaceholderColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            Button(
                onClick = { /*TODO*/ },
                Modifier.size(76.dp, 50.dp),
                shape = RectangleShape,
                colors = ButtonColors(
                    Color(0xFFFA8F2D),
                    Color.White,
                    Color(0xFFB0B0B0),
                    Color.White
                )
            ) {
                Image(
                    painterResource(R.drawable.search_icon),
                    contentDescription = "Search"
                )
            }
        }
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 185.dp)
                .size(1204.dp, 484.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFFF4F4F4)),
            Arrangement.SpaceEvenly,
            Alignment.CenterHorizontally
        ) {
            repeat(if ((currentPage+1)*4 > all.size && all.size > 4) (all.size % 4) else if (all.size >= 4 ) 4 else all.size) { index ->
                Box(
                    Modifier
                        .size(1106.dp, 102.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    deleteIndex = index
                                    offset = 0f
                                },
                                onDragEnd = {
                                    if (offset < -150.dp.toPx()) {
//                                        deleteIndex = all[currentPage * 4 + index].id
                                        deleteDialog = true
                                    }
                                    offset = 0f
                                }
                            ) { _, dragAmount ->
                                offset += dragAmount
                            }
                        }
                ) {
                    Text(
                        (currentPage * 4 + index + 1).toString(),
                        Modifier.padding(top = 10.dp),
                        color = Color(0xFFFA8F2D),
                        fontSize = 30.sp,
                        fontWeight = FontWeight(500),
                    )
                    Text(
                      all[currentPage * 4 + index].name,
                        Modifier.padding(start = 41.dp, top = 14.dp),
                        color = Color(0xFF363636),
                        fontSize = 24.sp,
                        fontWeight = FontWeight(500),
                    )
                    Text(
                        "IRF-${DecimalFormat("0000").format(all[currentPage * 4 + index].id)}",
                        Modifier.padding(start = 40.dp, top = 61.dp),
                        color = Color(0xFFABABAB),
                        fontSize = 17.sp,
                        fontWeight = FontWeight(600),
                    )
                    Button(
                        onClick ={
                            MySharedPreferences.setPatientId(context, all[currentPage*4+index].id )
                            onPatientAppointmentsClicked()
                        } ,
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(
                                if (index == deleteIndex) with(density) { offset.toDp() }
                                else 0.dp,
                                0.dp)
                            .padding(top = 16.dp, end = 18.dp)
                            .height(36.dp)
                            .border(1.dp, Color(0xFFFA8F2D), RoundedCornerShape(15.dp)),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0xFFFFFFFF)
                        ),
                        contentPadding = PaddingValues(23.dp, 0.dp)
                    ) {
                        Text(
                            "details",
                            Modifier.padding(end = 13.dp),
                            fontSize = 16.sp,
                            color = Color(0xFFFA8F2D),
                            fontWeight = FontWeight(500),
                        )
                        Image(
                            painterResource(R.drawable.arrow_icon),
                            contentDescription = "details"
                        )
                    }
                    val date2 = Date(all[currentPage*4+index].date_insert * 1000)  // Convert to milliseconds
                    val formatter1 = SimpleDateFormat("dd/MMMM/yyyy")
                    Text(
                        formatter1.format(date2),
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(
                                if (index == deleteIndex) with(density) { offset.toDp() }
                                else 0.dp,
                                0.dp)
                            .padding(top = 65.dp, end = 18.dp),
                        color = Color(0xFF363636),
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                    )
                    Image(
                        painterResource(R.drawable.delete_icon),
                        contentDescription = "Delete",
                        Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxHeight()
                            .width(
                                if (index == deleteIndex) with(density) { -offset.toDp() }
                                else 0.dp)
                            .background(Color(0xFFFA8F2D))
                            .padding(vertical = 35.dp)
                    )
                }
                if (index < 3)
                    HorizontalDivider(Modifier.width(1105.dp), 2.dp, Color(0xFFBDBDBD))
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 68.dp),
            Arrangement.spacedBy(7.dp),
            Alignment.CenterVertically
        ) {
            repeat(pageCount) { page ->
                Text(
                    (page + 1).toString(),
                    Modifier
                        .size(if (page == currentPage) 42.dp else 37.dp)
                        .background(
                            if (page == currentPage) Color(0xFFFA8F2D)
                            else Color(0x80FA8F2D),
                            CircleShape
                        )
                        .pointerInput(Unit) {
                            detectTapGestures {
                                currentPage = page
                            }
                        }
                        .wrapContentSize(unbounded = true),
                    color = Color.White,
                    fontSize = if (page == currentPage) 26.sp else 21.sp,
                    fontWeight = FontWeight(400),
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
fun PatientsListPreview() {
    AtiselTheme {
        PatientsListScreen()
    }
}
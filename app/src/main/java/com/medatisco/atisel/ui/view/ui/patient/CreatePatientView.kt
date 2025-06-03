package com.medatisco.atisel.ui.view.ui.patient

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.data.Patient
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.insertUser
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CreatePatientScreen(
    onPatientsClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var isMale by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var genderExpanded by remember { mutableStateOf(false) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }
    val context = LocalContext.current
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class))
    val realm = Realm.open(configuration)
    val all = realm.query<Patient>().find()
    val unixTimeMillis = System.currentTimeMillis()
    val patient = Patient().apply {
        id = all.size + 1
        name = firstName
        last_name = lastName
        phone_number = phoneNumber
        is_male = isMale?.not() ?: false
        date_insert = unixTimeMillis / 1000
    }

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
        Text(
            "Create new patient",
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 40.sp,
            fontWeight = FontWeight(500)
        )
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
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 185.dp)
                .size(1204.dp, 484.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFFF4F4F4))
        ) {
            Text(
                "First name",
                Modifier.padding(top = 45.dp, start = 48.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                firstName,
                onValueChange = { firstName = it/*TODO*/ },
                Modifier
                    .padding(top = 91.dp, start = 46.dp)
                    .size(532.dp, 71.dp),
                placeholder = { Text("") },
                textStyle = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight(400)
                ),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors().copy(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFFFA8F2D),
                    unfocusedTextColor = Color(0xFFFA8F2D),
                    focusedPlaceholderColor = Color(0xFFABABAB),
                    unfocusedPlaceholderColor = Color(0xFFABABAB),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            Text(
                "Last name",
                Modifier.padding(top = 45.dp, start = 648.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                lastName,
                onValueChange = { lastName = it/*TODO*/ },
                Modifier
                    .padding(top = 91.dp, start = 646.dp)
                    .size(532.dp, 71.dp),
                placeholder = { Text("") },
                textStyle = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight(400)
                ),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors().copy(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFFFA8F2D),
                    unfocusedTextColor = Color(0xFFFA8F2D),
                    focusedPlaceholderColor = Color(0xFFABABAB),
                    unfocusedPlaceholderColor = Color(0xFFABABAB),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            Text(
                "Phone number",
                Modifier.padding(top = 192.dp, start = 48.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                phoneNumber,
                onValueChange = { phoneNumber = it/*TODO*/ },
                Modifier
                    .padding(top = 238.dp, start = 46.dp)
                    .size(532.dp, 71.dp),
                placeholder = { Text("") },
                textStyle = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight(400)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors().copy(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFFFA8F2D),
                    unfocusedTextColor = Color(0xFFFA8F2D),
                    focusedPlaceholderColor = Color(0xFFABABAB),
                    unfocusedPlaceholderColor = Color(0xFFABABAB),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            Text(
                "Gender",
                Modifier.padding(top = 192.dp, start = 648.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                isMale?.let { if (it) "Male" else "Female" } ?: "",
                onValueChange = { if (it == "Male") isMale = true else isMale = false/*TODO*/ },
                Modifier
                    .padding(top = 238.dp, start = 646.dp)
                    .size(532.dp, 71.dp)
                    .clickable { genderExpanded = true },
                placeholder = { Text("") },
                textStyle = TextStyle(
                    fontSize = 21.sp,
                    fontWeight = FontWeight(400)
                ),
                enabled = false,
                trailingIcon = {
                    Image(
                        painterResource(R.drawable.stepper_down_icon),
                        contentDescription = null,
                        Modifier
                            .padding(30.dp)
                            .size(20.dp, 10.dp)
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors().copy(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedTextColor = Color(0xFFFA8F2D),
                    unfocusedTextColor = Color(0xFFFA8F2D),
                    disabledTextColor = Color(0xFFFA8F2D),
                    focusedPlaceholderColor = Color(0xFFABABAB),
                    unfocusedPlaceholderColor = Color(0xFFABABAB),
                    disabledPlaceholderColor = Color(0xFFABABAB),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            if (genderExpanded) {
                Column(
                    Modifier
                        .padding(top = (238 + 71).dp, start = 646.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .zIndex(100f)
                ) {
                    TextField(
                        "Male",
                        onValueChange = { /*TODO*/ },
                        Modifier
                            .size(532.dp, 71.dp)
                            .clickable {
                                isMale = true
                                genderExpanded = false
                            },
                        textStyle = TextStyle(
                            fontSize = 21.sp,
                            fontWeight = FontWeight(400)
                        ),
                        enabled = false,
                        colors = TextFieldDefaults.colors().copy(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedTextColor = Color(0xFFFA8F2D),
                            unfocusedTextColor = Color(0xFFFA8F2D),
                            disabledTextColor = Color(0xFFFA8F2D),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                    HorizontalDivider(Modifier.width(532.dp), 2.dp, Color(0xFFBDBDBD))
                    TextField(
                        "Female",
                        onValueChange = { /*TODO*/ },
                        Modifier
                            .size(532.dp, 71.dp)
                            .clickable {
                                isMale = false
                                genderExpanded = false
                            },
                        textStyle = TextStyle(
                            fontSize = 21.sp,
                            fontWeight = FontWeight(400)
                        ),
                        enabled = false,
                        colors = TextFieldDefaults.colors().copy(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedTextColor = Color(0xFFFA8F2D),
                            unfocusedTextColor = Color(0xFFFA8F2D),
                            disabledTextColor = Color(0xFFFA8F2D),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                }
            }
            Button(
                onClick = {
                    onPatientsClicked()
                    insertUser(realm,patient)
                          },
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
                    .size(532.dp, 71.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonColors(
                    Color(0xFFFA8F2D),
                    Color(0xFFFFFFFF),
                    Color(0xFFB0B0B0),
                    Color(0xFFFFFFFF)
                )
            ) {
                Text(
                    "Save",
                    fontSize = 29.sp,
                    fontWeight = FontWeight(600)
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
fun CreatePatientPreview() {
    AtiselTheme {
        CreatePatientScreen()
    }
}
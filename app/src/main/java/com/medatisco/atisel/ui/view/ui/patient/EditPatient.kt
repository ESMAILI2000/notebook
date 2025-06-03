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
import com.medatisco.atisel.ui.data.Appointment
import com.medatisco.atisel.ui.data.Patient
import com.medatisco.atisel.ui.data.WorkArea
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.findUserById
import com.medatisco.atisel.ui.view.ui.insertAppointment
import com.medatisco.atisel.ui.view.ui.updateUserById
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun EditPatientScreen(
    onPatientDetailsClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    val patientId = MySharedPreferences.getPatientId(context = context)
    val configuration = RealmConfiguration.create(schema = setOf(Patient::class))
    val realm = Realm.open(configuration)
    val user = findUserById(realm, patientId)
    var idUser by rememberSaveable { mutableStateOf(user?.id ?: 0) }
    var firstName by rememberSaveable { mutableStateOf(user?.name ?: "") }
    var lastName by rememberSaveable { mutableStateOf(user?.last_name ?: "") }
    var phoneNumber by rememberSaveable { mutableStateOf(user?.phone_number ?: "") }
    var isMale by rememberSaveable { mutableStateOf<Boolean?>(user?.is_male) }
    var genderExpanded by remember { mutableStateOf(false) }
    var onChanged by remember { mutableStateOf(false) }
    var shuttDownDialog by remember { mutableStateOf(0) }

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
            "Edit patient information",
           Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 40.sp,
            fontWeight = FontWeight(500)
        )
        Text(
            idUser.toString(),
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 96.dp),
            color = Color(0xFFABABAB),
            fontSize = 23.sp,
            fontWeight = FontWeight(500)
        )
        Button(
            onClick = {
                onPatientDetailsClicked()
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
                androidx.compose.ui.Modifier.padding(top = 45.dp, start = 48.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                firstName ,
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
                androidx.compose.ui.Modifier.padding(top = 45.dp, start = 648.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                lastName,
                onValueChange = { lastName = it/*TODO*/ },
                androidx.compose.ui.Modifier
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
                androidx.compose.ui.Modifier.padding(top = 192.dp, start = 48.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                phoneNumber,
                onValueChange = { phoneNumber = it/*TODO*/ },
                androidx.compose.ui.Modifier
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
                androidx.compose.ui.Modifier.padding(top = 192.dp, start = 648.dp),
                color = Color(0xFF363636),
                fontSize = 22.sp,
                fontWeight = FontWeight(600)
            )
            TextField(
                isMale?.let { if (it) "Male" else "Female" } ?: "",
                onValueChange = { if (it == "Male") isMale = true else isMale = false/*TODO*/ },
                androidx.compose.ui.Modifier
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
                        androidx.compose.ui.Modifier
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
                    androidx.compose.ui.Modifier
                        .padding(top = (238 + 71).dp, start = 646.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .zIndex(100f)
                ) {
                    TextField(
                        "Male",
                        onValueChange = { /*TODO*/ },
                        androidx.compose.ui.Modifier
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
                    HorizontalDivider(androidx.compose.ui.Modifier.width(532.dp), 2.dp, Color(0xFFBDBDBD))
                    TextField(
                        "Female",
                        onValueChange = { /*TODO*/ },
                        androidx.compose.ui.Modifier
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
            if (user?.name != firstName || user?.last_name != lastName || user?.phone_number != phoneNumber || user?.is_male != isMale)
                onChanged = true
            if (firstName == "" || lastName == "" || phoneNumber == "" || isMale == null)
                onChanged = false

            Button(
                onClick = {
                    if (onChanged)
                        updateUserById(realm, idUser, firstName,lastName,phoneNumber,isMale?.not() ?: false)
                    onPatientDetailsClicked()
//                    insertAppointment(realm1,appointment)
                },
               Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
                    .size(532.dp, 71.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonColors(
                    Color(if (onChanged) 0xFFFA8F2D else 0xFFB0B0B0),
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
            androidx.compose.ui.Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 31.dp),
            color = Color(0xFFABABAB),
            fontSize = 21.sp,
            fontWeight = FontWeight(400),
            letterSpacing = 2.sp
        )
    }
}

//fun findUserById(realm: Realm, patientId: Int): Patient? {
//    return realm.query<Patient>("id == $0", patientId).first().find()
//}

//fun updateUserById(realm: Realm, userId: Int, newName: String , newLastName: String, newPhoneNumber: String, newIsMale: Boolean) {
//    realm.writeBlocking {
//        val user = query<Patient>("id == $0", userId).first().find()
//        user?.name = newName
//        user?.last_name= newLastName
//        user?.phone_number = newPhoneNumber
//        user?.is_male = newIsMale
//    }
//}

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun EditPatientPreview() {
    AtiselTheme {
        EditPatientScreen()
    }
}
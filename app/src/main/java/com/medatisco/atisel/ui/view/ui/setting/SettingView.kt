package com.medatisco.atisel.ui.view.ui.setting

import android.annotation.SuppressLint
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatisco.atisel.R
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.view.ui.custom_view.BoxedTextInput
import com.medatisco.atisel.ui.utility.MySharedPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import kotlin.time.Duration.Companion.milliseconds


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SettingScreen(
    onHomeClicked: () -> Unit = {},
    onLoginAdminClicked: () -> Unit = {},
    onShuttDownClicked: () -> Unit = {},
    onDialogClicked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var itemSelect by rememberSaveable { mutableStateOf(SettingItem.profile) }
    var name by rememberSaveable { mutableStateOf("") }
    var lastPasswrd by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var lastPsswordClick by rememberSaveable { mutableStateOf(true) }
    var newPsswordClick by rememberSaveable { mutableStateOf(true) }
    var lastClickTime by rememberSaveable { mutableStateOf(0L) }
    var clickCount by rememberSaveable { mutableStateOf(0) }
    var versionNumber by rememberSaveable { mutableStateOf(300) }
    var mcuVersion by rememberSaveable { mutableStateOf(0) }
    var shuttDownDialog by rememberSaveable { mutableStateOf(0) }

    var varifyDialog = false
    var errorPassword by rememberSaveable { mutableStateOf(0) }  // 1: password is incorrect , 2: Password changed successfully
    var errorProfile by rememberSaveable { mutableStateOf(false) }
    val date = MySharedPreferences.getActivationDate(context)
    val serial = MySharedPreferences.getSerialNumber(context)
    val formatter = SimpleDateFormat("dd/MMMM/yyyy")

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            shuttDownDialog = MySharedPreferences.getUiOff(context)
        }
    }
    versionNumber = MySharedPreferences.getVersion(context)
    mcuVersion = MySharedPreferences.getConnectSerial(context)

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
            "Settings",
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 31.dp),
            color = Color(0xFFFA8F2D),
            fontSize = 40.sp,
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
                "Back",

                )
        }
        Column(
            Modifier
                .padding(top = 129.dp, start = 52.dp)
                .size(340.dp, 558.dp)
                .align(Alignment.TopStart),

            Arrangement.spacedBy(24.dp)
        )
        {
            Row(
                Modifier
                    .size(340.dp, 92.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (itemSelect == SettingItem.profile) Color(0xFFFA8F2D) else Color(
                            0xFFF4F4F4
                        )
                    )
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        itemSelect = SettingItem.profile
                    },
                Arrangement.spacedBy(24.dp),
            )
            {
                Icon(
                    painterResource(R.drawable.profile),
                    "Profile",
                    modifier
                        .padding(start = 40.dp, top = 25.dp),

                    if (itemSelect == SettingItem.profile){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    }

                )
                Text(
                    "Profile",
                    Modifier

                        .align(Alignment.CenterVertically),
                    if (itemSelect == SettingItem.profile){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )

            }
            Row(

                Modifier
                    .size(340.dp, 92.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (itemSelect == SettingItem.translate) Color(0xFFFA8F2D) else Color(
                            0xFFF4F4F4
                        )
                    )
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        itemSelect = SettingItem.translate
                    },
                Arrangement.spacedBy(24.dp)
            ) {
                Icon(
                    painterResource(R.drawable.translate),
                    "Profile",
                    modifier
                        .padding(start = 40.dp, top = 25.dp),
                    if (itemSelect == SettingItem.translate){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF3F87FF)
                    }
                )
                Text(
                    "Language",
                    Modifier

                        .align(Alignment.CenterVertically),
                    if (itemSelect == SettingItem.translate){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )

            }
            Row(
                Modifier
                    .size(340.dp, 92.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (itemSelect == SettingItem.chengPassword) Color(0xFFFA8F2D) else Color(
                            0xFFF4F4F4
                        )
                    )
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        itemSelect = SettingItem.chengPassword
                    },
                Arrangement.spacedBy(24.dp),

                ) {
                Icon(
                    painterResource(R.drawable.chengepassword),
                    "Profile",
                    modifier
                        .padding(start = 40.dp, top = 25.dp),
                    if (itemSelect == SettingItem.chengPassword){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF2D264B)
                    }
                )
                Text(
                    "Change password",
                    Modifier

                        .align(Alignment.CenterVertically),
                    if (itemSelect == SettingItem.chengPassword){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )

            }
            Row(
                Modifier
                    .size(340.dp, 92.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (itemSelect == SettingItem.serialNumber) Color(0xFFFA8F2D) else Color(
                            0xFFF4F4F4
                        )
                    )
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        itemSelect = SettingItem.serialNumber
                    },
                Arrangement.spacedBy(24.dp),

                ) {
                Icon(
                    painterResource(R.drawable.serialnumber),
                    "Profile",
                    modifier
                        .padding(start = 40.dp, top = 25.dp),
                    if (itemSelect == SettingItem.serialNumber){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF737171)
                    }
                )
                Text(
                    "Serial number",
                    Modifier

                        .align(Alignment.CenterVertically),
                    if (itemSelect == SettingItem.serialNumber){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )

            }
            Row(
                Modifier
                    .size(340.dp, 92.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (itemSelect == SettingItem.aboutUs) Color(0xFFFA8F2D) else Color(
                            0xFFF4F4F4
                        )
                    )
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        itemSelect = SettingItem.aboutUs
                    },
                Arrangement.spacedBy(24.dp),

                ) {
                Icon(
                    painterResource(R.drawable.aboutus),
                    "Profile",
                    modifier
                        .padding(start = 40.dp, top = 25.dp),
                    if (itemSelect == SettingItem.aboutUs){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF21B027)
                    }
                )
                Text(
                    "About us",
                    Modifier

                        .align(Alignment.CenterVertically),
                    if (itemSelect == SettingItem.aboutUs){
                        Color(0xFFFFFFFF)
                    }else{
                        Color(0xFF363636)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.roboto))
                )

            }
        }
        if (itemSelect == SettingItem.profile)
        {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
                Column (
                    modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .padding(top = 25.dp),
                    Arrangement.spacedBy(24.dp)
                ) {
                    if(errorProfile){
                        Box(
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 31.dp)
                                .size(532.dp, 52.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF21B028)),
                            Alignment.Center
                        ) {
                            Text(
                                "Profile saved successfully",
                                color = Color(0xFFFFFFFF),
                                fontSize = 28.sp,
                                fontWeight = FontWeight(400)
                            )
                        }
                    }
                    Text(
                        "Owner name",
                        Modifier

                            .padding(start = 143.dp),
                        color = Color(0xFF363636),
                        fontSize = 22.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                    TextField(
                        value = name,
                        onValueChange = { newName -> name = newName },
                        Modifier
                            .padding(start = 143.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        textStyle = TextStyle(
                            fontSize = 21.sp,
                            fontWeight = FontWeight(400)),
                        singleLine = true
                    )
//                    Scaffold(
//                        Modifier
//                            .background(Color(0xFFF4F4F4))
//                            .size(672.dp, 71.dp)
//                            .clip(RoundedCornerShape(15.dp))
//                            .padding(start = 143.dp),
//                        snackbarHost = { SnackbarHost(hostState = snackbarHostState)},
//
//                        ) {
                        Button(
                            onClick ={
                                if (name != "") {
                                    MySharedPreferences.setName(context, name)
                                    errorProfile = true
//                                    scope.launch {
//                                        snackbarHostState.showSnackbar("Profile saved successfully")
//                                    }
                                }
                            },
                            Modifier
                                .padding(start = 143.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFFFA8F2D))
                                .size(532.dp, 71.dp),
                            colors = ButtonColors(
                                Color.Transparent,
                                Color(0xFFFA8F2D),
                                Color.Transparent,
                                Color(0x80FA8F2D)
                            )
                        ){
                            Text(
                                "Save",
                                Modifier

                                    .padding(start = 0.dp),
                                color = Color(0xFFFFFFFF),
                                fontSize = 29.sp,
                                fontWeight = FontWeight(500),
                                fontFamily = FontFamily(Font(R.font.roboto))
                            )
                        }
//                    }

                }
            }

        } else if (itemSelect == SettingItem.translate){
            Column(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4)),
                Arrangement.spacedBy(24.dp)
            ){
                Column (
                    modifier
                        .padding(top = 45.dp)
                        .align(Alignment.CenterHorizontally),
                    Arrangement.spacedBy(8.dp)
                )
                {
                    Button(
                        onClick = { /*TODO*/ },
                        Modifier
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0x80FA8F2D)
                        )
                    ){
                        Text(
                            "English (Defalt)",
                            Modifier
                                .padding(start = 24.dp)
                                .weight(1f),
                            color = Color(0xFF363636),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                    Button(
                        onClick = { /*TODO*/ },
                        Modifier
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0x80FA8F2D)
                        )
                    ){
                        Text(
                            "فارسی",
                            Modifier
                                .padding(start = 24.dp)
                                .weight(1f),
                            color = Color(0xFF363636),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                    Button(
                        onClick = { /*TODO*/ },
                        Modifier

                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0x80FA8F2D)
                        )
                    ){
                        Text(
                            "Spain",
                            Modifier
                                .padding(start = 24.dp)
                                .weight(1f),
                            color = Color(0xFF363636),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                    Button(
                        onClick = { /*TODO*/ },
                        Modifier

                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0x80FA8F2D)
                        )
                    ){
                        Text(
                            "Turkish",
                            Modifier
                                .padding(start = 24.dp)
                                .weight(1f),
                            color = Color(0xFF363636),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                    Button(
                        onClick = { /*TODO*/ },
                        Modifier

                            .clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFFFFFFF))
                            .size(532.dp, 71.dp),
                        colors = ButtonColors(
                            Color.Transparent,
                            Color(0xFFFFFFFF),
                            Color.Transparent,
                            Color(0x80FA8F2D)
                        )
                    ){
                        Text(
                            "العربية",
                            Modifier
                                .padding(start = 24.dp)
                                .weight(1f),
                            color = Color(0xFF363636),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                    }
                }
                Button(
                    onClick = { /*TODO*/ },
                    Modifier
                        .padding(start = 143.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color(0xFFFA8F2D))
                        .size(532.dp, 71.dp),
                    colors = ButtonColors(
                        Color.Transparent,
                        Color(0xFFFA8F2D),
                        Color.Transparent,
                        Color(0x80FA8F2D)
                    )
                ){
                    Text(
                        "Save",
                        Modifier

                            .padding(start = 0.dp),
                        color = Color(0xFFFFFFFF),
                        fontSize = 29.sp,
                        fontWeight = FontWeight(500),
                        fontFamily = FontFamily(Font(R.font.roboto))
                    )
                }
            }

        } else if (itemSelect == SettingItem.chengPassword){

            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
                if(errorPassword == 1){
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 31.dp)
                            .size(532.dp, 52.dp)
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
                }
                if(errorPassword == 2){
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 31.dp)
                            .size(532.dp, 52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF21B028)),
                        Alignment.Center
                    ) {
                        Text(
                            "Password changed successfully",
                            color = Color(0xFFFFFFFF),
                            fontSize = 28.sp,
                            fontWeight = FontWeight(400)
                        )
                    }
                }
                Column (
                    modifier
                        .align(Alignment.Center),
                    Arrangement.spacedBy(24.dp)
                ) {
                    Column (
                        modifier
                            .padding(start = 0.dp)
                            .align(Alignment.CenterHorizontally),
                        Arrangement.spacedBy(8.dp)
                    ){
                        Text(
                            "Last password",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 22.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFFFFFFFF))
                        )
                        {
                            TextField(
                                value = lastPasswrd,
                                onValueChange = { if(it.length <= 6)  lastPasswrd = it },
                                Modifier
                                    .size(492.dp, 71.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = Color(0xFFFFFFFF),
                                    focusedContainerColor = Color(0xFFFFFFFF),
                                    unfocusedBorderColor = Color(0xFFFA8F2D),
                                    focusedBorderColor = Color(0xFFFA8F2D)

                                ),
                                textStyle = TextStyle(
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight(400)),
                                singleLine = true,
                                visualTransformation = if (lastPsswordClick) PasswordVisualTransformation() else VisualTransformation.None,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Icon(
                                painterResource(if (lastPsswordClick) R.drawable.hidepassword else R.drawable.showpassword),
                                "Profile",
                                modifier
//                                    .padding(start = 40.dp, top = 25.dp)
                                    .align(Alignment.CenterVertically)
                                    .background(Color(0xFFFFFFFF))
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            lastPsswordClick = !lastPsswordClick
                                        }
                                    },
                                Color(0xFFFA8F2D)

                            )
                        }
                    }
                    Column (
                        modifier
                            .padding(start = 0.dp)
                            .align(Alignment.CenterHorizontally),
                        Arrangement.spacedBy(8.dp)
                    ){
                        Text(
                            "New password",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 22.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFFFFFFFF))
                        ) {
                            TextField(
                                value = newPassword,
                                onValueChange = { if(it.length <= 6)  newPassword = it },
                                Modifier
                                    .size(492.dp, 71.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = Color(0xFFFFFFFF),
                                    focusedContainerColor = Color(0xFFFFFFFF),
                                    unfocusedBorderColor = Color(0xFFFA8F2D),
                                    focusedBorderColor = Color(0xFFFA8F2D),

                                    ),
                                textStyle = TextStyle(
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight(400)),
                                singleLine = true,
                                visualTransformation = if (newPsswordClick) PasswordVisualTransformation() else VisualTransformation.None,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Icon(
                                painterResource(if (newPsswordClick) R.drawable.hidepassword else R.drawable.showpassword),
                                "Profile",
                                modifier
//                                    .padding(start = 40.dp, top = 25.dp)
                                    .align(Alignment.CenterVertically)
                                    .background(Color(0xFFFFFFFF))
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            newPsswordClick = !newPsswordClick
                                        }
                                    },
                                Color(0xFFFA8F2D)

                            )
                        }
                    }
//                    Scaffold(
//                        Modifier
//                            .align(Alignment.CenterHorizontally)
//                            .size(532.dp, 71.dp),
//                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
//                    ){
                        Button(
                            onClick = {
                                if (lastPasswrd ==  MySharedPreferences.getPassword(context)){
                                    errorPassword = 2
                                    MySharedPreferences.setPassword(context, newPassword)
//                                    scope.launch {
//                                        snackbarHostState.showSnackbar("Password changed successfully")
//                                    }
                                }else{
                                    errorPassword = 1
                                }
                            },
                            Modifier
                                .padding(start = 0.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFFFA8F2D))
                                .align(Alignment.CenterHorizontally)
                                .size(532.dp, 71.dp),
                            colors = ButtonColors(
                                Color.Transparent,
                                Color(0xFFFA8F2D),
                                Color.Transparent,
                                Color(0x80FA8F2D)
                            )
                        ){
                            Text(
                                "Save",
                                Modifier

                                    .padding(start = 0.dp),
                                color = Color(0xFFFFFFFF),
                                fontSize = 29.sp,
                                fontWeight = FontWeight(500),
                                fontFamily = FontFamily(Font(R.font.roboto))
                            )
                        }
//                    }

                }
            }
        } else if (itemSelect == SettingItem.passwordVaify) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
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
                        "The code has been sent to number",
                        color = Color(0xFF363636),
                        fontSize = 25.sp,
                        fontWeight = FontWeight(500)
                    )
                    Text(
                        "+98919 096 0683",
                        color = Color(0xFF363636),
                        fontSize = 25.sp,
                        fontWeight = FontWeight(500)
                    )
                    BoxedTextInput(
                        "",
                        6,
                        onValueChange = { /*TODO*/ },
                        Modifier.padding(top = 70.dp),
                        textStyle = TextStyle(fontSize = 56.sp),
                        textBorderShape = CircleShape,
                        filledTextBorderColor = Color(0xFFFA8F2D),
                        emptyTextBorderColor = Color(0xFFFA8F2D),
                        textArrangement = Arrangement.spacedBy(8.dp),
                        keyboardOptions = KeyboardOptions(
                            autoCorrect = false,
                            keyboardType = KeyboardType.NumberPassword
                        ),
                    )
                    Button(
                        onClick = {
                            varifyDialog = true
                        },
                        Modifier
                            .padding(top = 93.dp)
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
                            fontWeight = FontWeight(500)
                        )
                    }
                }
            }
        } else if (itemSelect == SettingItem.serialNumber){

            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
                Column (
                    modifier
                        .padding(start = 24.dp, top = 24.dp)
                        .align(Alignment.CenterStart),
                    Arrangement.spacedBy(32.dp)
                ) {
                    Column (
                        modifier
                            .padding(start = 24.dp)
                            .align(Alignment.Start),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Device activation date",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Text(
                            text = if (date != null) formatter.format(date) else "",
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
                            .padding(start = 24.dp)
                            .align(Alignment.Start),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Serial number",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Text(
                            text =  serial.toString(),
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
                            .padding(start = 24.dp)
                            .align(Alignment.Start),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "MCU version",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Text(
                            mcuVersion.toString(),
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
                            .padding(start = 24.dp)
                            .align(Alignment.Start),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Software version",
                            Modifier

                                .padding(start = 0.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        val currentTime = System.currentTimeMillis()
                                        if (currentTime - lastClickTime <= 1000) { // بررسی فاصله زمانی بین کلیک‌ها
                                            clickCount++
                                            if (clickCount == 10) { // بررسی تعداد کلیک‌ها
                                                onLoginAdminClicked()
//                                                clickCount = 0 // بازنشانی شمارنده برای کلیک‌های بعدی
                                            }
                                            lastClickTime = currentTime
                                        } else {
                                            clickCount =
                                                0 // اگر فاصله زمانی بیشتر از 1 ثانیه شد، شمارنده را به صفر برسان
                                            lastClickTime =
                                                currentTime // به‌روزرسانی زمان آخرین کلیک
                                        }
                                    }
                                },
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Text(
                            text = if (versionNumber != 300) versionNumber.toString() else "",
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
                            .padding(start = 24.dp)
                            .align(Alignment.Start),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Barcode",
                            Modifier

                                .padding(start = 0.dp),
                            color = Color(0xFF363636),
                            fontSize = 25.sp,
                            fontWeight = FontWeight(500),
                            fontFamily = FontFamily(Font(R.font.roboto))
                        )
                        Image(
                            painterResource(R.drawable.barkod),
                            "Serial"
                        )
                    }
                }
            }

        }else if (itemSelect == SettingItem.aboutUs){

            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 129.dp, start = 415.dp)
                    .size(818.dp, 558.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFF4F4F4))
            ){
                Image(
                    painterResource(R.drawable.frame),
                    "About ud",
                    modifier
                        .size(743.dp, 504.dp)
                        .align(Alignment.Center)
                        .fillMaxSize()

                )
            }

        }
        if (varifyDialog) {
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
                    Image(
                        painterResource(R.drawable.succsess),
                        "Password changed successfully",
                        modifier
                            .size(168.dp, 168.dp)
                            .align(Alignment.CenterHorizontally)
                            .fillMaxSize()

                    )
                    Text(
                        "Password changed successfully",
                        Modifier.padding(top = 20.dp),
                        color = Color(0xFF21B028),
                        fontSize = 30.sp,
                        fontWeight = FontWeight(500)
                    )
                }
            }
        }

    }
}

@Preview(
    showBackground = true,
    apiLevel = 26,
    device = "spec:width=1280dp,height=800dp"
)
@Composable
fun SettingPreview() {
    AtiselTheme {
        SettingScreen()
    }
}
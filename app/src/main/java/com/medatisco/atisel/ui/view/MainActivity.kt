package com.medatisco.atisel.ui.view

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.app.admin.SystemUpdatePolicy
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.UserManager
import android.provider.Settings
import android.view.View
import android_serialport_api.SerialPort
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.medatisco.atisel.ui.Application.MyDeviceAdminReceiver
import com.medatisco.atisel.ui.send
import com.medatisco.atisel.ui.theme.AtiselTheme
import com.medatisco.atisel.ui.utility.MySharedPreferences
import com.medatisco.atisel.ui.view.ui.home.HomeScreen
import com.medatisco.atisel.ui.view.ui.kiosk_mode.AdminScreen
import com.medatisco.atisel.ui.view.ui.kiosk_mode.LoginAdminScreen
import com.medatisco.atisel.ui.view.ui.password.EnterPasswordScreen
import com.medatisco.atisel.ui.view.ui.patient.CreatePatientScreen
import com.medatisco.atisel.ui.view.ui.patient.EditPatientScreen
import com.medatisco.atisel.ui.view.ui.patient.PatientAppointmentsScreen
import com.medatisco.atisel.ui.view.ui.patient.PatientDetailsScreen
import com.medatisco.atisel.ui.view.ui.patient.PatientsListScreen
import com.medatisco.atisel.ui.view.ui.setting.SettingScreen
import com.medatisco.atisel.ui.view.ui.splash.SplashScreen
import com.medatisco.atisel.ui.view.ui.treatment.PatientSearchScreen
import com.medatisco.atisel.ui.view.ui.treatment.SkinType
import com.medatisco.atisel.ui.view.ui.treatment.SkinTypeScreen
import com.medatisco.atisel.ui.view.ui.treatment.TherapeuticModesScreen
import com.medatisco.atisel.ui.view.ui.welcome.ShuttDownScreen
import kotlinx.coroutines.delay
import java.io.File
import kotlin.concurrent.thread
import kotlin.experimental.and
import kotlin.experimental.xor


@Suppress("DEPRECATION")
class MainActivity : ComponentActivity() {
    private lateinit var mAdminComponentName: ComponentName
    private lateinit var mDevicePolicyManager: DevicePolicyManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
          setContent{
            AtiselTheme(darkTheme = false, dynamicColor = false) {
                    MyApp(modifier = Modifier.fillMaxSize())
            }
              MySharedPreferences.setConnectSerial(this,0)
              startReadingThread()

              mAdminComponentName = MyDeviceAdminReceiver.getComponentName(this)
              mDevicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

              if (MySharedPreferences.getOffKioskMode(this)){
                  if (mDevicePolicyManager.isDeviceOwnerApp(packageName)) {
                      // You are the owner!
                      setKioskPolicies(true, isAdmin())
                  } else {
                      // setKioskPolicies(true, isAdmin())
                      // Please contact your system administrator
                  }
              }
        }
    }

//    //دریافت سیگنال از دستگاه و ارسال تایید به دستگاه
    private val sentAcknowledges = mutableMapOf<Byte, Boolean>()

    private fun generateAcknowledgeByte(register: Byte, value: Byte) = (register xor value) and 0x7f

    val port = SerialPort(File("/dev/ttyS4"), 9600, 0,0,0,0,0)
    val outputStream = port.outputStream

    fun startReadingThread() {
        Thread {
            val input = ByteArray(4) // با توجه به اندازه داده دریافتی تنظیم کنید
            while (true) {
                val bytesRead = port.inputStream.read(input)
                if (bytesRead > 0) {
                    if (input.size == 2 && sentAcknowledges.containsKey(input[1])) {
                        sentAcknowledges[input[1]] = true
                    } else if (input[3] == generateAcknowledgeByte(
                            input[1],
                            input[2]
                        )
                    ){
                        send1(0xfe.toByte(), input[3])
                        runOnUiThread {
                            when (input[1].toUByte().toInt()) {
                                12 -> {
                                    MySharedPreferences.setLeftHand(this,input[2].toUByte().toInt())
                                }
                                14 -> {
                                    MySharedPreferences.setRightHand(this,input[2].toUByte().toInt())
                                }
                                15 -> {
                                    MySharedPreferences.setTreatmentTimer(this,input[2].toUByte().toInt())
                                }
                                16 -> {
                                    MySharedPreferences.setVersion(this,1)
                                }
                                18 -> {
                                    MySharedPreferences.setUiOff(this,input[2].toUByte().toInt())
                                }
                            }
                        }
                    }
                }
            }
        }.start()
    }

     fun send1(register: Byte, value: Byte) {
        val request =
            byteArrayOf(0xff.toByte(), register, value, generateAcknowledgeByte(register, value))
        sentAcknowledges[request[3]] = false

        outputStream.write(request)
        MySharedPreferences.setConnectSerial(this,1)
//    port.close()
    }

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun MyApp(modifier: Modifier = Modifier) {

    var lunch by remember { mutableStateOf(LunchActivity.splash
    ) }
    // false => patient list to create patient true => patient search to create appointments
    var isPatientOrTherapist by rememberSaveable { mutableStateOf<Boolean>(false) }
    var skinType by rememberSaveable { mutableStateOf(SkinType.BodyMassage) }

    Surface(modifier) {
        if (lunch == LunchActivity.splash) {

            SplashScreen()
            // Simulate loading or delay
            LaunchedEffect(key1 = true) {
                delay(2000)
                // Navigate to main screen
                lunch = LunchActivity.password
            }
        } else if (lunch == LunchActivity.welcome) {
//            LaunchedEffect(key1 = true) {
//                delay(2000)
//                lunch = LunchActivity.password
//            }
        } else if (lunch == LunchActivity.password) {
            EnterPasswordScreen(onHomeClicked = { lunch = LunchActivity.home }, onShuttDownClicked = { lunch = LunchActivity.shutDown },
                onDialogClicked = { setImmersiveMode(true) })
        } else if (lunch == LunchActivity.home) {
            HomeScreen(
                onTreatmentClicked = { lunch = LunchActivity.therapeuticModes },
                onPatientsClicked = { lunch = LunchActivity.patientlist },
                onSettingClicked = { lunch = LunchActivity.setting },
                onPasswordClicked = { lunch = LunchActivity.password },
                onShuttDownClicked = { lunch = LunchActivity.shutDown },
                onDialogClicked = { setImmersiveMode(true) })
            if (!MySharedPreferences.getOffKioskMode(this)){
                MySharedPreferences.setOffKioskMode(this,true)
            }

        } else if (lunch == LunchActivity.therapeuticModes) {
            TherapeuticModesScreen(
                onHomeClicked = { lunch = LunchActivity.home },
                onSkinBodyClicked = { lunch = LunchActivity.skinType
                                    skinType = SkinType.BodyMassage},
                onSkinFacialClicked = {lunch = LunchActivity.skinType
                    skinType = SkinType.Facial},
                onSkinRejuvenationClicked = {lunch = LunchActivity.skinType
                    skinType = SkinType.Rejuvenation},
                onPatientsClicked = { lunch = LunchActivity.patientSearch },
                onShuttDownClicked = { lunch = LunchActivity.shutDown },
//                onDialogClicked = {
//                                  },
                onDisDialogClicked = {setImmersiveMode(true)}
            )
        } else if (lunch == LunchActivity.patientlist) {
            PatientsListScreen(
                onHomeClicked = { lunch = LunchActivity.home },
//                onWellcomClicked = {lunch = LunchActivity.welcome},
                onCreatePatientClicked = { lunch = LunchActivity.createPatient
                                         isPatientOrTherapist=false},
                onPatientAppointmentsClicked = { lunch = LunchActivity.patientAppointment },
                onShuttDownClicked = { lunch = LunchActivity.shutDown },onDialogClicked = { setImmersiveMode(true) })
        } else if (lunch == LunchActivity.setting) {
            SettingScreen(onHomeClicked = { lunch = LunchActivity.home },onLoginAdminClicked = { lunch = LunchActivity.loingAdmin },
                onShuttDownClicked = { lunch = LunchActivity.shutDown },onDialogClicked = { setImmersiveMode(true) })
        } else if (lunch == LunchActivity.skinType) {
            SkinTypeScreen(skinType,onThereautyModesClicked = { lunch = LunchActivity.therapeuticModes }, onShuttDownClicked = {lunch = LunchActivity.shutDown},
                onDialogClicked = { setImmersiveMode(true) })
        } else if (lunch == LunchActivity.createPatient) {
            CreatePatientScreen(onPatientsClicked = { if (isPatientOrTherapist) lunch = LunchActivity.patientSearch else lunch = LunchActivity.patientlist },
                onShuttDownClicked = {lunch = LunchActivity.shutDown},onDialogClicked = { setImmersiveMode(true) })
        } else if (lunch == LunchActivity.patientAppointment) {
            PatientAppointmentsScreen(onPatientsClicked = { lunch = LunchActivity.patientlist },onPatientDetailsClicked = { lunch = LunchActivity.patientDetails },
                    onShuttDownClicked = {lunch = LunchActivity.shutDown}
            , onThereautyModesClicked = {lunch = LunchActivity.therapeuticModes},onDialogClicked = { setImmersiveMode(true) })
        }else if (lunch == LunchActivity.patientDetails) {
            PatientDetailsScreen(onPatientAppointmentsClicked = {lunch = LunchActivity.patientAppointment}, onPatientEditClicked = {lunch = LunchActivity.editPatient},
                onShuttDownClicked = {lunch = LunchActivity.shutDown},onDialogClicked = { setImmersiveMode(true) })
        }else if (lunch == LunchActivity.editPatient){
            EditPatientScreen(onPatientDetailsClicked = {lunch=LunchActivity.patientDetails},onShuttDownClicked = {lunch = LunchActivity.shutDown},
                onDialogClicked = { setImmersiveMode(true) })
        }else if (lunch == LunchActivity.patientSearch){
            PatientSearchScreen(onCreatePatientClicked = { isPatientOrTherapist=true
                lunch = LunchActivity.createPatient }, onTherapeuticClicked = { lunch = LunchActivity.therapeuticModes },onShuttDownClicked = {lunch = LunchActivity.shutDown},
                onDialogClicked = { setImmersiveMode(true) })
        }else if (lunch == LunchActivity.loingAdmin){
            LoginAdminScreen(onAdminClicked = { lunch = LunchActivity.admin }, onShuttDownClicked = {lunch = LunchActivity.shutDown},onDialogClicked = { setImmersiveMode(true) })
        }else if (lunch == LunchActivity.shutDown){
            ShuttDownScreen()
            LaunchedEffect(key1 = true) {
                delay(2000)
                // Navigate to main screen
                send(11,1)
            }
        } else if (lunch == LunchActivity.admin){
            AdminScreen(onSettingClicked = {lunch = LunchActivity.setting}, onShuttDownClicked = {lunch = LunchActivity.shutDown},
                onStopKioskModeClicked = {setKioskPolicies(false, isAdmin())},onDialogClicked = { setImmersiveMode(true) })
        }
    }
}
    private fun isAdmin() = mDevicePolicyManager.isDeviceOwnerApp(packageName)

    private fun setKioskPolicies(enable: Boolean, isAdmin: Boolean) {
        if (isAdmin) {
            setRestrictions(enable)
            enableStayOnWhilePluggedIn(enable)
            setUpdatePolicy(enable)
            setAsHomeApp(enable)
            setKeyGuardEnabled(enable)
        }
        setLockTask(enable, isAdmin)
        setImmersiveMode(enable)
    }

    private fun setLockTask(start: Boolean, isAdmin: Boolean) {
        if (isAdmin) {
            mDevicePolicyManager.setLockTaskPackages(
                mAdminComponentName, if (start) arrayOf(packageName) else arrayOf()
            )
        }
        if (start) {
            startLockTask()
        } else {
            stopLockTask()
        }
    }

    // region restrictions
    private fun setRestrictions(disallow: Boolean) {
        setUserRestriction(UserManager.DISALLOW_SAFE_BOOT, disallow)
        setUserRestriction(UserManager.DISALLOW_FACTORY_RESET, disallow)
        setUserRestriction(UserManager.DISALLOW_ADD_USER, disallow)
        setUserRestriction(UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA, disallow)
        setUserRestriction(UserManager.DISALLOW_ADJUST_VOLUME, disallow)
        mDevicePolicyManager.setStatusBarDisabled(mAdminComponentName, disallow)
    }

    private fun setUserRestriction(restriction: String, disallow: Boolean) = if (disallow) {
        mDevicePolicyManager.addUserRestriction(mAdminComponentName, restriction)
    } else {
        mDevicePolicyManager.clearUserRestriction(mAdminComponentName, restriction)
    }

    private fun setAsHomeApp(enable: Boolean) {
        if (enable) {
            val intentFilter = IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            }
            mDevicePolicyManager.addPersistentPreferredActivity(
                mAdminComponentName, intentFilter, ComponentName(packageName, MainActivity::class.java.name)
            )
        } else {
            mDevicePolicyManager.clearPackagePersistentPreferredActivities(
                mAdminComponentName, packageName
            )
        }
    }

    private fun setKeyGuardEnabled(enable: Boolean) {
        mDevicePolicyManager.setKeyguardDisabled(mAdminComponentName, !enable)
    }

    private fun enableStayOnWhilePluggedIn(active: Boolean) = if (active) {
        mDevicePolicyManager.setGlobalSetting(
            mAdminComponentName,
            Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
            (BatteryManager.BATTERY_PLUGGED_AC
                    or BatteryManager.BATTERY_PLUGGED_USB
                    or BatteryManager.BATTERY_PLUGGED_WIRELESS).toString()
        )
    } else {
        mDevicePolicyManager.setGlobalSetting(mAdminComponentName, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, "0")
    }

    private fun setUpdatePolicy(enable: Boolean) {
        if (enable) {
            mDevicePolicyManager.setSystemUpdatePolicy(
                mAdminComponentName,
                SystemUpdatePolicy.createWindowedInstallPolicy(60, 120)
            )
        } else {
            mDevicePolicyManager.setSystemUpdatePolicy(mAdminComponentName, null)
        }
    }

    @Suppress("DEPRECATION")
    private fun setImmersiveMode(enable: Boolean) {
        if (enable) {
            val flags = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
            window.decorView.systemUiVisibility = flags
        } else {
            val flags = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    )
            window.decorView.systemUiVisibility = flags
        }
    }
}




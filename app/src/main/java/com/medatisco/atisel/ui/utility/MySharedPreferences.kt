package com.medatisco.atisel.ui.utility

import android.content.Context
import java.util.Date

object MySharedPreferences {
    private fun getSharedPreferences(context: Context) =
        context.getSharedPreferences("Atisel", Context.MODE_PRIVATE)

    fun getAdminPassword(context: Context) =
        getSharedPreferences(context).getString("AdminPassword", "894681")

    fun getPassword(context: Context) =
        getSharedPreferences(context).getString("Password", "111111")

    fun setPassword(context: Context, password: String) =
        getSharedPreferences(context).edit().putString("Password", password).apply()

    fun getName(context: Context) = getSharedPreferences(context).getString("FirstName", "")

    fun setName(context: Context, firstName: String) =
        getSharedPreferences(context).edit().putString("FirstName", firstName).apply()

    fun getTotalShots(context: Context) =
        getSharedPreferences(context).getInt("TotalShots", 0)

    fun setTotalShots(context: Context, totalShots: Int) =
        getSharedPreferences(context).edit().putInt("TotalShots", totalShots).apply()

    fun getActivationDate(context: Context) =
        Date(getSharedPreferences(context).getLong("ActivationDate", 0))

    fun setActivationDate(context: Context, activationDate: Date) =
        getSharedPreferences(context).edit().putLong("ActivationDate", activationDate.time).apply()

    fun getSerialNumber(context: Context) =
        getSharedPreferences(context).getString("SerialNumber", "")

    fun setSerialNumber(context: Context, serialNumber: String) =
        getSharedPreferences(context).edit().putString("SerialNumber", serialNumber).apply()

    fun getPatientId(context: Context) =
        getSharedPreferences(context).getInt("PatientId", 0)

    fun setPatientId(context: Context, patientId: Int) =
        getSharedPreferences(context).edit().putInt("PatientId", patientId).apply()

    fun getStartTime(context: Context) =
        getSharedPreferences(context).getLong("StartTime", 0L)

    fun setStartTime(context: Context, start: Long) =
        getSharedPreferences(context).edit().putLong("StartTime", start).apply()

    fun getEndTime(context: Context) =
        getSharedPreferences(context).getLong("EndTime", 0L)

    fun setEndTime(context: Context, end: Long) =
        getSharedPreferences(context).edit().putLong("EndTime", end).apply()

    fun getDurationOfWork(context: Context) =
        getSharedPreferences(context).getInt("DurationOfWork", 0)

    fun setDurationOfWork(context: Context, work: Int) =
        getSharedPreferences(context).edit().putInt("DurationOfWork", work).apply()

    fun isBodyMassage(context: Context) = getSharedPreferences(context).getBoolean("BodyMassage", false)

    fun setBodyMassage(context: Context, active: Boolean) =
        getSharedPreferences(context).edit().putBoolean("BodyMassage", active).apply()

    fun isFacial(context: Context) = getSharedPreferences(context).getBoolean("Facial", false)

    fun setFacial(context: Context, active: Boolean) =
        getSharedPreferences(context).edit().putBoolean("Facial", active).apply()

    fun isRejuvenation(context: Context) = getSharedPreferences(context).getBoolean("Rejuvenation", false)

    fun setRejuvenation(context: Context, active: Boolean) =
        getSharedPreferences(context).edit().putBoolean("Rejuvenation", active).apply()

    fun getLeftHand(context: Context) = getSharedPreferences(context).getInt("LeftHand", 0)

    fun setLeftHand(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("LeftHand", firstName).apply()

    fun getRightHand(context: Context) = getSharedPreferences(context).getInt("RightHand", 0)

    fun setRightHand(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("RightHand", firstName).apply()

    fun getTreatmentTimer(context: Context) = getSharedPreferences(context).getInt("TreatmentTimer", 0)

    fun setTreatmentTimer(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("TreatmentTimer", firstName).apply()

    fun getVersion(context: Context) = getSharedPreferences(context).getInt("Version", 300)

    fun setVersion(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("Version", firstName).apply()

    fun getUiOff(context: Context) = getSharedPreferences(context).getInt("UiOff", 0)

    fun setUiOff(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("UiOff", firstName).apply()

    fun getConnectSerial(context: Context) = getSharedPreferences(context).getInt("ConnectSerial", 0)

    fun setConnectSerial(context: Context, firstName: Int) =
        getSharedPreferences(context).edit().putInt("ConnectSerial", firstName).apply()

    fun getOffKioskMode(context: Context) =
        getSharedPreferences(context).getBoolean("OffKioskMode", true)

    fun setOffKioskMode(context: Context, offKioskMode: Boolean) =
        getSharedPreferences(context).edit().putBoolean("OffKioskMode", offKioskMode).apply()
}
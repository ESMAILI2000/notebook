package com.medatisco.atisel.ui.view

import com.medatisco.atisel.ui.data.Patient
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query

enum class LunchActivity {
    splash,
    welcome,
    password,
    home,
    setting,
    skinType,
    therapeuticModes,
    patientlist,
    createPatient,
    patientAppointment,
    patientDetails,
    editPatient,
    patientSearch,
    loingAdmin,
    admin,
    test,
    shutDown
}
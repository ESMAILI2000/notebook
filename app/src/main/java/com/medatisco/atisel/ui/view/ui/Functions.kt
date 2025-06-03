package com.medatisco.atisel.ui.view.ui

import android.annotation.SuppressLint
import com.medatisco.atisel.ui.data.Appointment
import com.medatisco.atisel.ui.data.Patient
import io.reactivex.rxjava3.subjects.BehaviorSubject
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.RealmResults
import tp.xmaihh.serialport.bean.ComBean
import java.io.File
import kotlin.experimental.and
import kotlin.experimental.xor


fun insertUser(realm: Realm, patient: Patient) {
    realm.writeBlocking { // this : MutableRealm
        val managedPerson = copyToRealm(patient)
    }
}

fun findUserById(realm: Realm, patientId: Int): Patient? {
        return realm.query<Patient>("id == $0", patientId).first().find()
}

fun findUserAll(realm: Realm): RealmResults<Patient> {
    return realm.query<Patient>("is_deleted == false").find()
}

fun updateUserById(realm: Realm, userId: Int, newName: String , newLastName: String, newPhoneNumber: String, newIsMale: Boolean) {
    realm.writeBlocking {
        val user = query<Patient>("id == $0", userId).first().find()
        user?.name = newName
        user?.last_name= newLastName
        user?.phone_number = newPhoneNumber
        user?.is_male = newIsMale
    }
}

fun deleteUserById(realm: Realm, userId: Int) {
    realm.writeBlocking {
        val user = query<Patient>("id == $0", userId).first().find()
        user?.is_deleted = true
    }
}

fun insertAppointment(realm: Realm, appointment: Appointment) {
    realm.writeBlocking { // this : MutableRealm
        val managedPerson = copyToRealm(appointment)
    }
}


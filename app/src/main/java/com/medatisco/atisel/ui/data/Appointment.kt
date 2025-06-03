package com.medatisco.atisel.ui.data

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class Appointment : RealmObject {
    @PrimaryKey
    var id: Int = 0
    var patient_id: Int = 0
    var date: Long=0L
    var start_time: Long = 0L
    var end_time: Long = 0L
    var duration_of_work : Int = 0
    var worked_areas : WorkArea? = null
}

class WorkArea : RealmObject {
    var body_massage : Boolean = false
    var facial : Boolean = false
    var rejuvenation : Boolean = false
}
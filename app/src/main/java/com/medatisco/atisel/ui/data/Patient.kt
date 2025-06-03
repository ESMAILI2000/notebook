package com.medatisco.atisel.ui.data

import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class Patient : RealmObject {
    @PrimaryKey
    var id: Int = 0
    var name: String = "Foo"
    var last_name: String = ""
    var phone_number: String = ""
    var is_male: Boolean = false
    var is_deleted: Boolean = false
    var date_insert: Long=0L
}
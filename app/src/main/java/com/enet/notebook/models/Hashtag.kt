package com.enet.notebook.model

import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

// مدل هشتگ (Hashtag)
open class Hashtag : RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId.invoke()
    var name: String = ""
    var createdAt: Long = System.currentTimeMillis()

    // رابطه معکوس برای دسترسی به یادداشت‌های این هشتگ
    var notes: RealmList<Note>? = null
}
package com.enet.notebook.model

import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

// مدل دسته‌بندی (Category)
open class Category : RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId.invoke()
    var name: String = ""
    var color: String = "#6200EE" // رنگ پیش‌فرض
    var createdAt: Long = System.currentTimeMillis()

    // رابطه معکوس برای دسترسی به یادداشت‌های این دسته
    var notes: RealmList<Note>? = null
}
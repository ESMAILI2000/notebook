package com.enet.notebook.model

import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

open class Note : RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId.invoke()
    var title: String = ""
    var content: String = ""
    var createdAt: Long = System.currentTimeMillis()
    var updatedAt: Long = System.currentTimeMillis()
    var isPinned: Boolean = false
    var isArchived: Boolean = false

    // رابطه با دسته‌بندی (یک یادداشت می‌تواند یک دسته داشته باشد یا نداشته باشد)
    var category: Category? = null

    // رابطه با هشتگ‌ها (یک یادداشت می‌تواند چندین هشتگ داشته باشد)
    var hashtags: RealmList<Hashtag> = realmListOf()

    // توابع کمکی
    fun updateTimestamp() {
        updatedAt = System.currentTimeMillis()
    }
}
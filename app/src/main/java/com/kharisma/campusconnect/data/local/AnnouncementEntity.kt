package com.kharisma.campusconnect.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    // ID dari server dipakai sebagai primary key (bukan autoGenerate),
    // sehingga data yang sama selalu menimpa baris yang sama.
    @PrimaryKey
    val serverId: Int,
    val title: String,
    val body: String,
    val cachedAt: Long
)

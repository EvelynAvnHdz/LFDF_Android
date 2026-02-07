package com.ifd.scr.licenciafederaldigital.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String?,
    val lastName1: String?,
    val lastName2: String?,
    val curp: String?,
    val phone: String?,
    val email: String?,
    val password: String?,
    val pin: String?
)

package com.ifd.scr.licenciafederaldigital.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "media",
    foreignKeys = [
        ForeignKey(
            entity = LicenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["license_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String?,
    val mime: String?,
    val value: String?,
    val license_id: Int
)

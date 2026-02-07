package com.ifd.scr.licenciafederaldigital.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "remarks",
    foreignKeys = [
        ForeignKey(
            entity = LicenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["license_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RemarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String?,
    val value: String?,
    val license_id: Int
)


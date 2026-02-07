package com.ifd.scr.licenciafederaldigital.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.MediaEntity

data class LicenseWithMedia(
    @Embedded val license: LicenseEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "license_id"
    )
    val media: List<MediaEntity>
)

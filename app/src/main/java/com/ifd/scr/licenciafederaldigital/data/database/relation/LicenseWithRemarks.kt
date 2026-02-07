package com.ifd.scr.licenciafederaldigital.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity



data class LicenseWithRemarks(
    @Embedded val license: LicenseEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "license_id"
    )
    val remarks: List<RemarkEntity>
)

package com.ifd.scr.licenciafederaldigital.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity

data class UserWithLicense(
    @Embedded val user: UserEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "user_id"
    )
    val license: LicenseEntity?
)

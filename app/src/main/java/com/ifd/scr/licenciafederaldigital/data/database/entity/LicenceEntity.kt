package com.ifd.scr.licenciafederaldigital.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "licenses",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LicenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val transporte: Int?,
    val nombre: String?,
    val appellido_paterno: String?,
    val appellido_materno: String?,
    val rfc: String?,
    val nacionalidad: String?,
    val num_licencia: String?,
    val inicio_vigencia: String?,
    val fin_vigencia: String?,
    val num_expediente_med: String?,
    val expedicion: String?,
    val antiguedad: String?,
    val lugar_tramite: String?,
    val capacidades: String?,
    val empresa: String?,
    val text_validez: String?,
    val validez: String?,
    val tipo_licencia: String?,
    val tipo_licencia_articulo: String?,
    val nombre_titular: String?,
    val nombre_director: String?,
    val cargo_director: String?,
    val curp: String?,
    val leyenda: String?,
    val leyenda2: String?,
    val user_id: Int
)

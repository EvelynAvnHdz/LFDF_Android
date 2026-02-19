package com.ifd.scr.licenciafederaldigital.data.model

import com.google.gson.annotations.SerializedName

data class TermsModels(
    val count: Int,
    val next: String,
    val previous: String,
    val results: List<TermsResult>
)

data class TermsResult(
    val ICVELEYENDA: String,
    val CDSCLEYENDA :String
)

//FORMULARIO
data class SignUpUser(
    val curp : String,
    val telefono : String,
    val contrasena : String
)
data class responseForms(
    //val message: String
    val send_sms: String,
    val codigo: String,
    val nombre: String,
    val apellidop: String,
    val apellidom: String,
    val correo: String
)


//TOKENS
data class TokenModel(
    val curp: String,
    val expediente: String
)

data class ResponseToken(
    val token: String
)


data class LoginDataModel(
    val password: String,
    val expediente_medico: String?
)

data class LicenciaResponse(
    @SerializedName("licencia")
    val licencia: Licencia
)

data class Licencia(
    @SerializedName("transporte")
    val transporte: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("appellido_paterno")
    val apellidoPaterno: String,

    @SerializedName("appellido_materno")
    val apellidoMaterno: String,

    @SerializedName("rfc")
    val rfc: String,

    @SerializedName("curp")
    val curp: String,

    @SerializedName("nacionalidad")
    val nacionalidad: String,

    @SerializedName("num_licencia")
    val numLicencia: String,

    @SerializedName("inicio_vigencia")
    val inicioVigencia: String,

    @SerializedName("fin_vigencia")
    val finVigencia: String,

    @SerializedName("expedicion")
    val expedicion: String,

    @SerializedName("antiguedad")
    val antiguedad: String,

    @SerializedName("validez")
    val validez: String,

    @SerializedName("tipo_licencia")
    val tipoLicencia: String,

    @SerializedName("text_validez")
    val textValidez: String,

    @SerializedName("num_expediente_med")
    val numExpedienteMed: Int,

    @SerializedName("lugar_tramite")
    val lugarTramite: String,

    @SerializedName("tipo_licencia_articulo")
    val tipoLicenciaArticulo: String,

    @SerializedName("capacidades")
    val capacidades: String,

    @SerializedName("empresa")
    val empresa: String,

    @SerializedName("nombre_director")
    val nombreDirector: String,

    @SerializedName("cargo_director")
    val cargoDirector: String,

    @SerializedName("media")
    val media: Media,

    @SerializedName("observaciones")
    val observaciones: ObsModel,

    val leyenda: String
)


data class Media(
    @SerializedName("image")
    val image: Image,
    val firma: Image
)

data class Image(
    @SerializedName("mime")
    val mime: String,

    @SerializedName("base64")
    val base64: String
)

data class ObsModel(
    val LENTES: String,
    val DIABETES: String,
    @SerializedName("HIPERTENSIÓN")
    val HIPERTENSION: String,
)


data class UserJWT(
        val nombre: String,
        val apellidop: String,
        val apellidom: String,
        )


data class ErrorResponse(
    val errors: Map<String, String>
)

data class UserInfoData(
    val curp: String,
    val expediente: String
)
data class ScannedLicenseData(
    val tipo: String = "",
    val nombre: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val rfc: String = "",
    val curp: String = "",
    val nacionalidad: String = "",
    val numLicencia: String = "",
    val inicioVigencia: String = "",
    val finVigencia: String = "",
    val expedicion: String = "",
    val antiguedad: String = "",
    val leyenda: String = "",
    val validez: String = "",
    val tipoLicencia: String = "",
    val tipoLicenciaArticulo: String = "",
    val numExpedienteMed: String = "",
    val lugarTramite: String = "",
    val empresa: String = "",
    val capacidades: String = "",
    val textValidez: String = "",
    val nombreDirector: String = "",
    val cargoDirector: String = "",
    val leyenda2: String = "",
    val observaciones: String = ""
)

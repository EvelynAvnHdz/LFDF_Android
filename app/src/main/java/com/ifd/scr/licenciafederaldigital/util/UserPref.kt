package com.ifd.scr.licenciafederaldigital.util

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.annotations.SerializedName
import com.ifd.scr.licenciafederaldigital.data.model.Image
import com.ifd.scr.licenciafederaldigital.data.model.Licencia
import com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse
import com.ifd.scr.licenciafederaldigital.data.model.Media
import com.ifd.scr.licenciafederaldigital.data.model.ObsModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.serializer
import org.json.JSONObject

val Context.dataStore by preferencesDataStore(name = "user_prefs")

object UserPrefs {
    private val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
    private val USER_PASSWORD = stringPreferencesKey("user_password")
    private val PHONE = stringPreferencesKey("phone")
    private val EMAIL = stringPreferencesKey("email")
    private val PIN = stringPreferencesKey("pin")
    private val ITEMS = intPreferencesKey("intentos")
    val BLOQUEO_TIME = longPreferencesKey("bloqueo_time")
    private val LICENCIA_ESCANEADA = stringPreferencesKey("licencia_escaneada")

    private val LICENCIA = stringPreferencesKey("licencia")


    fun isTermsAccepted(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[TERMS_ACCEPTED] ?: false
        }
    }
    suspend fun setTermsAccepted(context: Context, value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[TERMS_ACCEPTED] = value
        }
    }
    suspend fun setPassword(context: Context, password: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_PASSWORD] = password
        }
    }
    suspend fun setPhone(context: Context, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[PHONE] = phone
        }
    }
    suspend fun setEmail(context: Context, email: String?) {
        context.dataStore.edit { prefs ->
            prefs[EMAIL] = email as String
        }
    }

    suspend fun setPIN(context: Context, pin: String?) {
        context.dataStore.edit { prefs ->
            if (pin != null) {
                prefs[PIN] = pin
            } else {
                prefs.remove(PIN)
            }
        }
    }

    suspend fun setIntentos(context: Context, intentos: Int?) {
        context.dataStore.edit { prefs ->
            if (intentos != null) {
                prefs[ITEMS] = intentos

                if (intentos >= 4) {
                    prefs[BLOQUEO_TIME] = System.currentTimeMillis()
                }

            } else {
                prefs.remove(ITEMS)
                prefs.remove(BLOQUEO_TIME)
            }
        }
    }

    suspend fun verificarBloqueo(context: Context) {
        val prefs = context.dataStore.data.first()

        val bloqueoTime = prefs[BLOQUEO_TIME] ?: return

        val ahora = System.currentTimeMillis()
        val horas24 = 24 * 60 * 60 * 1000L


        if (ahora - bloqueoTime >= horas24) {

            setIntentos(context, null)
        }

    }
    suspend fun saveLicenciaEscaneada(context: Context, licencia: Licencia) {

        val json = JSONObject().apply {
            put("leyenda", licencia.leyenda)
            put("tipoLicencia", licencia.tipoLicencia)
        }

        context.dataStore.edit {
            it[LICENCIA_ESCANEADA] = json.toString()
        }
    }

    fun getLicenciaEscaneada(context: Context): Flow<LicenciaEscaneada?> {
        return context.dataStore.data.map { prefs ->

            val jsonString = prefs[LICENCIA_ESCANEADA] ?: return@map null

            val json = JSONObject(jsonString)

            LicenciaEscaneada(
                leyenda = json.optString("leyenda"),
                tipoLicencia = json.optString("tipoLicencia")
            )
        }
    }

    suspend fun saveLicenciaScan(context: Context, licencia: Licencia) {
        context.dataStore.edit { prefs ->
            try {
                // 1. Creamos el objeto JSON principal
                val json = JSONObject()

                // 2. Mapeamos los datos básicos
                json.put("transporte", licencia.transporte?:0)
                json.put("nombre", licencia.nombre)
                json.put("appellido_paterno", licencia.apellidoPaterno)
                json.put("appellido_materno", licencia.apellidoMaterno)
                json.put("rfc", licencia.rfc)
                json.put("curp", licencia.curp)
                json.put("nacionalidad", licencia.nacionalidad)
                json.put("num_licencia", licencia.numLicencia)
                json.put("inicio_vigencia", licencia.inicioVigencia)
                json.put("fin_vigencia", licencia.finVigencia)
                json.put("expedicion", licencia.expedicion)
                json.put("antiguedad", licencia.antiguedad)
                json.put("validez", licencia.validez)
                json.put("tipo_licencia", licencia.tipoLicencia)
                json.put("text_validez", licencia.textValidez)
                json.put("num_expediente_med", licencia.numExpedienteMed?:0)
                json.put("lugar_tramite", licencia.lugarTramite)
                json.put("tipo_licencia_articulo", licencia.tipoLicenciaArticulo)
                json.put("capacidades", licencia.capacidades)
                json.put("empresa", licencia.empresa)
                json.put("nombre_director", licencia.nombreDirector)
                json.put("cargo_director", licencia.cargoDirector)
                json.put("leyenda", licencia.leyenda)

                // 3. Mapeamos el objeto Media (Imágenes)
                val mediaJson = JSONObject()

                val imageJson = JSONObject()
                imageJson.put("mime", licencia.media.image.mime)
                imageJson.put("base64", licencia.media.image.base64)
                mediaJson.put("image", imageJson)

                val firmaJson = JSONObject()
                firmaJson.put("mime", licencia.media.firma.mime)
                firmaJson.put("base64", licencia.media.firma.base64)
                mediaJson.put("firma", firmaJson)

                json.put("media", mediaJson)

                // 4. Mapeamos las Observaciones
                json.put("LENTES", licencia.observaciones.LENTES)
                json.put("DIABETES", licencia.observaciones.DIABETES)
                json.put("HIPERTENSION", licencia.observaciones.HIPERTENSION)

                // 5. Guardamos el String resultante en DataStore
                prefs[LICENCIA_ESCANEADA] = json.toString()

            } catch (e: Exception) {
                e.printStackTrace()
                // Aquí podrías manejar el error de serialización
            }
        }
    }



//    fun getLicenciaScan(context: Context): Flow<Licencia?> {
//        return context.dataStore.data.map { prefs ->
//
//            val jsonString = prefs[LICENCIA_ESCANEADA] ?: return@map null
//
//            val json = JSONObject(jsonString)
//            val mediaJson = json.optJSONObject("media")
//             Licencia(
//                 transporte = json.optString("transporte").toInt() ?: 0,
//                 nombre = json.optString("nombre"),
//                 apellidoPaterno = json.optString("appellido_paterno"),
//                 apellidoMaterno = json.optString("appellido_materno"),
//                 rfc = json.optString("rfc"),
//                 curp = json.optString("curp"),
//                 nacionalidad = json.optString("nacionalidad"),
//                 numLicencia = json.optString("num_licencia"),
//                 inicioVigencia = json.optString("inicio_vigencia"),
//                 finVigencia = json.optString("fin_vigencia"),
//                 expedicion = json.optString("expedicion"),
//                 antiguedad = json.optString("antiguedad"),
//                 validez = json.optString("validez"),
//                 tipoLicencia = json.optString("tipo_licencia"),
//                 textValidez = json.optString("text_validez"),
//                 numExpedienteMed = json.optString("num_expediente_med").toInt() ?:0 ,
//                 lugarTramite = json.optString("lugar_tramite"),
//                 tipoLicenciaArticulo = json.optString("tipo_licencia_articulo"),
//                 capacidades = json.optString("capacidades"),
//                 empresa = json.optString("empresa"),
//                 nombreDirector = json.optString("nombre_director"),
//                 cargoDirector = json.optString("cargo_director"),
//                 media = Media(
//                     image = mediaJson?.optJSONObject("image")?.let { imageJson ->
//                         Image(
//                             mime = imageJson.optString("mime"),
//                             base64 = imageJson.optString("base64")
//                         )
//                     }as Image,
//                     firma = mediaJson?.optJSONObject("firma")?.let { firmaJson ->
//                         Image(
//                             mime = firmaJson.optString("mime"),
//                             base64 = firmaJson.optString("base64")
//                         )
//                     } as Image
//                 ),
//                 observaciones = ObsModel(
//                     LENTES = json.optString("LENTES"),
//                     DIABETES = json.optString("DIABETES"),
//                     HIPERTENSION = json.optString("HIPERTENSION")
//                 ),
//                 leyenda = json.optString("leyenda")
//
//
//             )
//        }
//    }
fun getLicenciaScan(context: Context): Flow<Licencia?> {
    return context.dataStore.data.map { prefs ->
        val jsonString = prefs[LICENCIA_ESCANEADA] ?: return@map null

        val json = JSONObject(jsonString)
        val mediaJson = json.optJSONObject("media")

        Licencia(
            // USAR toIntOrNull() para evitar el crash
            transporte = json.optString("transporte").toIntOrNull() ?: 0,
            nombre = json.optString("nombre"),
            apellidoPaterno = json.optString("appellido_paterno"),
            apellidoMaterno = json.optString("appellido_materno"),
            rfc = json.optString("rfc"),
            curp = json.optString("curp"),
            nacionalidad = json.optString("nacionalidad"),
            numLicencia = json.optString("num_licencia"),
            inicioVigencia = json.optString("inicio_vigencia"),
            finVigencia = json.optString("fin_vigencia"),
            expedicion = json.optString("expedicion"),
            antiguedad = json.optString("antiguedad"),
            validez = json.optString("validez"),
            tipoLicencia = json.optString("tipo_licencia"),
            textValidez = json.optString("text_validez"),
            numExpedienteMed = json.optString("num_expediente_med").toIntOrNull() ?: 0,
            lugarTramite = json.optString("lugar_tramite"),
            tipoLicenciaArticulo = json.optString("tipo_licencia_articulo"),
            capacidades = json.optString("capacidades"),
            empresa = json.optString("empresa"),
            nombreDirector = json.optString("nombre_director"),
            cargoDirector = json.optString("cargo_director"),
            media = Media(
                image = mediaJson?.optJSONObject("image")?.let { imageJson ->
                    Image(
                        mime = imageJson.optString("mime"),
                        base64 = imageJson.optString("base64")
                    )
                } ?: Image("", ""), // Evita el "as Image" forzado que puede dar null pointer
                firma = mediaJson?.optJSONObject("firma")?.let { firmaJson ->
                    Image(
                        mime = firmaJson.optString("mime"),
                        base64 = firmaJson.optString("base64")
                    )
                } ?: Image("", "")
            ),
            observaciones = ObsModel(
                LENTES = json.optString("LENTES"),
                DIABETES = json.optString("DIABETES"),
                HIPERTENSION = json.optString("HIPERTENSION")
            ),
            leyenda = json.optString("leyenda")
        )
    }
}


    fun getPassword(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[USER_PASSWORD]
        }
    fun getEmail(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[EMAIL]
        }
    fun getPhone(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[PHONE]
        }


    fun getPIN(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[PIN]
        }


    suspend fun getIntentos(context: Context): Int {
        val prefs = context.dataStore.data.first()
        return prefs[ITEMS] ?: 0
    }

    suspend fun resetIntentos(context: Context) {
        context.dataStore.edit {
            it.remove(ITEMS)
            it.remove(BLOQUEO_TIME)
        }
    }
    suspend fun estaBloqueado(context: Context): Boolean {

        val prefs = context.dataStore.data.first()

        val intentos = prefs[ITEMS] ?: 0
        val bloqueoTime = prefs[BLOQUEO_TIME] ?: return false

        if (intentos < 4) return false

        val ahora = System.currentTimeMillis()
        val horas24 = 24 * 60 * 60 * 1000L

        return (ahora - bloqueoTime) < horas24
    }

    suspend fun setLicencia(context: Context, licencia: String) {
        context.dataStore.edit { prefs ->
            prefs[LICENCIA] = licencia
        }
    }
    fun getLicencia(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[LICENCIA]
        }

    suspend fun clearLicenciaScan(context: Context) {
        context.dataStore.edit { preferences ->
            preferences.remove(LICENCIA_ESCANEADA)
            // preferences.clear()
        }
    }




}

data class LicenciaEscaneada(
    val leyenda: String?,
    val tipoLicencia: String?
)







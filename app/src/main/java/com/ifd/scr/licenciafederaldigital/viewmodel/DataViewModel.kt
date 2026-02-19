package com.ifd.scr.licenciafederaldigital.viewmodel

import android.util.Log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse
import com.ifd.scr.licenciafederaldigital.data.model.LoginDataModel
import com.ifd.scr.licenciafederaldigital.data.model.SignUpUser
import com.ifd.scr.licenciafederaldigital.data.model.TermsModels
import com.ifd.scr.licenciafederaldigital.data.model.UserInfoData
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.data.model.responseForms
import com.ifd.scr.licenciafederaldigital.data.remote.ApiService
import com.ifd.scr.licenciafederaldigital.data.remote.RetrofitClient
import com.ifd.scr.licenciafederaldigital.data.repository.DataRepository
import com.ifd.scr.licenciafederaldigital.util.UserPrefs
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException

class DataViewModel: ViewModel() {
    private val api = RetrofitClient.instance.create(ApiService::class.java)
    private val repository = DataRepository(api)

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _termsResult = MutableStateFlow<TermsModels?>(null)
    val termsResult: StateFlow<TermsModels?> = _termsResult

    private val _formsResult = MutableStateFlow<responseForms?>(null)
    val     formsResult: StateFlow<responseForms?> = _formsResult

    private val _licenceResult = MutableStateFlow<LicenciaResponse?>(null)
    val     licenceResult: StateFlow<LicenciaResponse?> = _licenceResult

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    val _response = MutableStateFlow<Boolean>(true)
    val response: StateFlow<Boolean> = _response




    private val _error = MutableStateFlow<String>("")
    val     error: StateFlow<String> = _error

    private val _validationErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val validationErrors: StateFlow<Map<String, String>> = _validationErrors



    // Nuevo StateFlow para manejar estados
    private val _loadState = MutableStateFlow<LicenseLoadState>(LicenseLoadState.Idle)
    val loadState: StateFlow<LicenseLoadState> = _loadState.asStateFlow()

    private val _update = MutableStateFlow<Boolean>(false)
    val update: StateFlow<Boolean> = _update.asStateFlow()


    fun termsCondition() {
        viewModelScope.launch {
            _loading.value = true

            val response = withTimeoutOrNull(10_000) {
                repository.getTerminsAndConditions()
            }

            if (response != null) {
                Log.e("TERMINOS Y CONDICIONES", response.toString())
                _termsResult.value = response
            } else {
                _termsResult.value = null
                _error.value = "Estamos teniendo problemas en conseguir información. Intenta más tarde."
            }

            _loading.value = false
        }
    }


    fun dataForms(curp: String, telefono: String, contrasena: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = ""
                _validationErrors.value = emptyMap()
                _formsResult.value = null

                val response = repository.sendDataForms(SignUpUser(curp, telefono, contrasena))
                Log.e("RESPONSE RECEIVED", "Response: $response")
                _formsResult.value = response
                Log.e("FORMS RESULT SET", "formsResult.value: ${_formsResult.value}")

            } catch (e: HttpException) {
                _formsResult.value = null
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("ERROR HTTP", "Code: ${e.code()}, Body: $errorBody")

                if (errorBody != null) {
                    try {
                        Log.e("Error body", errorBody)
                        val jsonError = JSONObject(errorBody)

                        if (jsonError.has("errors")) {
                            val errorsObject = jsonError.getJSONObject("errors")
                            val errorsMap = mutableMapOf<String, String>()

                            errorsObject.keys().forEach { key ->
                                val errorValue = errorsObject.getString(key)
                                errorsMap[key] = errorValue
                                Log.e("VALIDATION ERROR", "$key: $errorValue")
                            }

                            _validationErrors.value = errorsMap
                            _error.value = errorsMap.values.firstOrNull() ?: "Error de validación"
                        }
                        else if (jsonError.has("message") && jsonError.get("message") is String) {
                            val message = jsonError.getString("message")
                            _error.value = message
                            _validationErrors.value = mapOf("telefono" to message)
                            Log.e("ERROR MESSAGE", message)
                        }
                        else {
                            val errorsMap = mutableMapOf<String, String>()

                            jsonError.keys().forEach { key ->
                                val errorValue = jsonError.get(key)

                                val message = when (errorValue) {
                                    is JSONArray -> {
                                        if (errorValue.length() > 0) {
                                            errorValue.getString(0)
                                        } else {
                                            "Error de validación"
                                        }
                                    }
                                    is String -> errorValue
                                    else -> errorValue.toString()
                                }

                                errorsMap[key] = message
                                Log.e("VALIDATION ERROR", "$key: $message")
                            }

                            _validationErrors.value = errorsMap
                            _error.value = errorsMap.values.firstOrNull() ?: "Error de validación"
                        }

                    } catch (jsonException: Exception) {
                        Log.e("JSON PARSE ERROR", jsonException.message.toString())
                        _error.value = errorBody
                    }
                } else {
                    _error.value = "Error HTTP ${e.code()}: ${e.message()}"
                }

            } catch (e: Exception) {
                _formsResult.value = null
                Log.e("ERROR GENERAL", e.message.toString())
                _error.value = e.message ?: "Error desconocido"

            } catch (e: TimeoutCancellationException) {
                _error.value = "Tiempo de espera agotado."
            }finally {
                _loading.value = false
            }
        }
    }
/*
    fun getLicense(password: String, expediente_medico: String?) {
        Log.e("DATA RESPONSE VIEWMODEL 1: ", "${password} ${expediente_medico}")
        viewModelScope.launch {
            try {
                _loading.value = true
                val response = repository.getLicencia(LoginDataModel(password,expediente_medico))
                Log.e("DATA RESPONSE VIEWMODEL 2: ", response.licencia.observaciones.toString())
                _licenceResult.value = response

            } catch (e: Exception) {
                _licenceResult.value = null
            } finally {
                _loading.value = false
            }
        }
    }


    */
fun getLicense(password: String, expedienteMedico: String?) {
    viewModelScope.launch {
        _loadState.value = LicenseLoadState.Loading

        try {
            // La llamada a la API devuelve directamente LicenciaResponse
            val response = repository.getLicencia(LoginDataModel(password, expedienteMedico))

            // Verificar si la licencia existe en la respuesta
            if (response.licencia != null) {
                _licenceResult.value = response
                _loadState.value = LicenseLoadState.Success(response)
                _update.value = true
            } else {
                // Si no hay licencia en la respuesta, es un error
                _loadState.value = LicenseLoadState.Error(
                    "No se encontró información de la licencia",
                    null
                )
                Log.e("DataViewModel", "Response sin licencia: $response")
            }
        } catch (e: retrofit2.HttpException) {
            // Manejar errores HTTP específicos
            val errorMessage = when (e.code()) {
                401 -> "Credenciales inválidas. Por favor, verifica tus datos."
                404 -> "No se encontró la licencia."
                500 -> "Error del servidor. Intenta más tarde."
                else -> "Error del servidor: ${e.code()}"
            }
            _loadState.value = LicenseLoadState.Error(errorMessage, e.code())
            Log.e("DataViewModel", "HttpException ${e.code()}: ${e.message()}")
            _update.value = false
        } catch (e: java.net.UnknownHostException) {
            _loadState.value = LicenseLoadState.Error("Sin conexión a internet", null)
            Log.e("DataViewModel", "Sin conexión: ${e.message}", e)
            _update.value = false
        } catch (e: java.net.SocketTimeoutException) {
            _loadState.value = LicenseLoadState.Error("Tiempo de espera agotado", null)
            Log.e("DataViewModel", "Timeout: ${e.message}", e)
            _update.value = false
        } catch (e: Exception) {
            val errorMessage = "Error: ${e.localizedMessage ?: "Desconocido"}"
            _loadState.value = LicenseLoadState.Error(errorMessage, null)
            _update.value = false
            Log.e("DataViewModel", "Exception: ${e.message}", e)
        }
    }
}

    fun resetState() {
        _loadState.value = LicenseLoadState.Idle
    }


    fun clearError() {
        _error.value = ""
    }

    fun clearLicenceResult() {
        _licenceResult.value = null
    }

    fun getToken(curp: String, expediente: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = ""

                val response = repository.getToken(
                    UserInfoData(curp, expediente)
                )

                _token.value = response.token

                Log.e("TOKEN RECIBIDO", response.token)

            } catch (e: Exception) {
                _token.value = null
                _error.value = e.message ?: "Error al obtener token"
                Log.e("ERROR TOKEN", e.message.toString())
            } finally {
                _loading.value = false
            }
        }
    }
/*
    fun validJWT(userJWT: UserJWT) {
        viewModelScope.launch {
            try {
                _licenceResult.value = null
                val tokenActual = _token.value

                if (tokenActual.isNullOrEmpty()) {
                    _error.value = "No hay token disponible"
                    return@launch
                }

                _loading.value = true


                val response = repository.validJWT(
                    "Bearer $tokenActual",
                    userJWT
                )

                _licenceResult.value = response

                Log.e("JWT VALIDADO", response.toString())

            } catch (e: Exception) {
                _formsResult.value = null
                _error.value = e.message ?: "Error al validar JWT"
                Log.e("ERROR JWT", e.message.toString())
            } finally {

            }
        }
    }
    */
fun validJWT(userJWT: UserJWT) {
    viewModelScope.launch {

        val tokenActual = _token.value

        if (tokenActual.isNullOrEmpty()) {
            _error.value = "No hay token disponible"
            return@launch
        }

        try {
            // 🔥 1 limpiar estado anterior
            _error.value = ""
            _licenceResult.value = null

            // 🔥 2 activar loading
            _loading.value = true

            // 🔥 3 llamada API
            val response = repository.validJWT(
                "Bearer $tokenActual",
                userJWT
            )

            // 🔥 4 pequeña pausa opcional para forzar recomposición visual
            // delay(100)

            // 🔥 5 guardar nueva info
            _licenceResult.value = response

            Log.e("JWT VALIDADO", response.toString())




        } catch (e: Exception) {
            _licenceResult.value = null
            _error.value = e.message ?: "Error al validar JWT"
            _response.value = false
            Log.e("ERROR JWT", e.message.toString())

        } finally {
            // 🔥 6 apagar loading SIEMPRE
            _loading.value = false
        }
    }
}





}
// Estado para manejar la carga de licencia
sealed class LicenseLoadState {
    object Idle : LicenseLoadState()
    object Loading : LicenseLoadState()
    data class Success(val data: LicenciaResponse) : LicenseLoadState() // Cambiado a LicenciaResponse
    data class Error(val message: String, val code: Int? = null) : LicenseLoadState()
}
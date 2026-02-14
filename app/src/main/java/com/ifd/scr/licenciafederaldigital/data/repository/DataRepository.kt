package com.ifd.scr.licenciafederaldigital.data.repository
import com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse
import com.ifd.scr.licenciafederaldigital.data.model.LoginDataModel
import com.ifd.scr.licenciafederaldigital.data.model.ResponseToken
import com.ifd.scr.licenciafederaldigital.data.model.SignUpUser
import com.ifd.scr.licenciafederaldigital.data.model.TermsModels
import com.ifd.scr.licenciafederaldigital.data.model.UserInfoData
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.data.model.responseForms
import com.ifd.scr.licenciafederaldigital.data.remote.ApiService

class DataRepository(
    private val apiService: ApiService
) {
    suspend fun getTerminsAndConditions(): TermsModels {
        return apiService.termsAndConditions()
    }

    suspend fun sendDataForms(data:SignUpUser): responseForms {
        return apiService.signUpUser(data)
    }

    suspend fun getLicencia(data: LoginDataModel): LicenciaResponse {
        return apiService.loginData (data)
    }

    suspend fun getToken(data: UserInfoData): ResponseToken {
        return apiService.getToken(data)
    }

    suspend fun validJWT(token: String, userJWT: UserJWT): LicenciaResponse {
        return apiService.validJWT(token, userJWT)
    }





}
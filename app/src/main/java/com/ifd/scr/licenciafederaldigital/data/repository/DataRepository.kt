package com.ifd.scr.licenciafederaldigital.data.repository
import com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse
import com.ifd.scr.licenciafederaldigital.data.model.LoginDataModel
import com.ifd.scr.licenciafederaldigital.data.model.SignUpUser
import com.ifd.scr.licenciafederaldigital.data.model.TermsModels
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


}
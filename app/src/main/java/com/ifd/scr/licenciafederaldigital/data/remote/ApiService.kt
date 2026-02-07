package com.ifd.scr.licenciafederaldigital.data.remote

import com.ifd.scr.licenciafederaldigital.data.model.LicenciaResponse
import com.ifd.scr.licenciafederaldigital.data.model.LoginDataModel
import com.ifd.scr.licenciafederaldigital.data.model.ResponseToken
import com.ifd.scr.licenciafederaldigital.data.model.SignUpUser
import com.ifd.scr.licenciafederaldigital.data.model.TermsModels
import com.ifd.scr.licenciafederaldigital.data.model.TokenModel
import com.ifd.scr.licenciafederaldigital.data.model.UserJWT
import com.ifd.scr.licenciafederaldigital.data.model.responseForms
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("Terms/")
    suspend fun termsAndConditions(): TermsModels
    @POST("SignUpUser/")
    suspend fun signUpUser(@Body signUpUser: SignUpUser): responseForms

    @POST("tokens/")
    suspend fun tokensData(@Body TokenModel: TokenModel): ResponseToken
    @POST("login/")
    suspend fun loginData(@Body LoginDataModel: LoginDataModel): LicenciaResponse

    @POST("login/jwt/")
    suspend fun validJWT(@Body UserJWT: UserJWT): responseForms

}
package com.ifd.scr.licenciafederaldigital.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.dao.LicenseDao
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.MediaEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.relation.LicenseWithMedia
import com.ifd.scr.licenciafederaldigital.data.model.Media
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LicenseViewModel(private val licenseDao: LicenseDao): ViewModel() {

    private val _localLicenseWithMedia = MutableStateFlow<LicenseWithMedia?>(null)
    val localLicenseWithMedia: StateFlow<LicenseWithMedia?> = _localLicenseWithMedia.asStateFlow()

    private val _localLicense = MutableStateFlow<LicenseEntity?>(null)
    val localLicense: StateFlow<LicenseEntity?> = _localLicense.asStateFlow()

    private val _localMedia = MutableStateFlow<List<MediaEntity>?>(null)
    val localMedia: StateFlow<List<MediaEntity>?> = _localMedia.asStateFlow()

    private val _localRemarks = MutableStateFlow<List<RemarkEntity>?>(null)
    val localRemarks: StateFlow<List<RemarkEntity>?> = _localRemarks.asStateFlow()

    fun saveLicense(license: LicenseEntity) {
        viewModelScope.launch {
            try {
                licenseDao.insertLicense(license)
                _localLicense.value = license
                Log.e("LICENCIA", "Licencia guardada/actualizada: ${license.nombre}")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar licencia: ${e.message}", e)
            }
        }
    }

    fun saveMedia(media: Media) {
        viewModelScope.launch {
            try {
                val mediaEntities = listOf(
                    MediaEntity(
                        name = "image",
                        mime = media.image.mime,
                        value = media.image.base64,
                        license_id = 1
                    ),
                    MediaEntity(
                        name = "firma",
                        mime = media.firma.mime,
                        value = media.firma.base64,
                        license_id = 1
                    )
                )

                licenseDao.insertMedia(mediaEntities)
                Log.e("MEDIA", "Media guardada: ${mediaEntities.size} elementos")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar media: ${e.message}", e)
            }
        }
    }

    fun saveRemarks(remarks: List<RemarkEntity>) {
        viewModelScope.launch {
            try {
                licenseDao.insertRemarks(remarks)
                Log.e("REMARKS", "Remarks guardadas: ${remarks.size} elementos")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar remarks: ${e.message}", e)
            }
        }
    }


    fun loadLocalLicense(userId: Int) {
        viewModelScope.launch {
            try {
                val licenseWithMedia = licenseDao.getLicenseWithMedia(userId.toString()).first()

                _localLicenseWithMedia.value = licenseWithMedia
                _localLicense.value = licenseWithMedia?.license
                _localMedia.value = licenseWithMedia?.media

                Log.e("LOCAL_LICENSE", "Licencia cargada: ${licenseWithMedia?.license?.nombre}")
                Log.e("LOCAL_MEDIA", "Media cargada: ${licenseWithMedia?.media?.size ?: 0} elementos")


                licenseWithMedia?.media?.forEach { mediaItem ->
                    Log.e("MEDIA_ITEM", "Name: ${mediaItem.name}, Mime: ${mediaItem.mime}, Value length: ${mediaItem.value?.length}")
                }

            } catch (e: Exception) {
                Log.e("ERROR", "Error al cargar licencia local: ${e.message}", e)
                _localLicenseWithMedia.value = null
                _localLicense.value = null
                _localMedia.value = null
            }
        }
    }

    fun loadLocalRemarks(licenseId: Int) {
        viewModelScope.launch {
            try {
                val remarks = licenseDao.getRemarksByLicenseId(licenseId).first()
                _localRemarks.value = remarks
                Log.e("LOCAL_REMARKS", "Remarks cargadas: ${remarks.size} elementos")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al cargar remarks: ${e.message}", e)
                _localRemarks.value = null
            }
        }
    }

    class LicenseViewModelFactory(
        private val database: AppDatabase
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LicenseViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return LicenseViewModel(database.licenseDao()) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
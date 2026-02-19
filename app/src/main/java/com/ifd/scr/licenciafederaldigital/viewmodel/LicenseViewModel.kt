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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LicenseViewModel(private val licenseDao: LicenseDao) : ViewModel() {

    private val _localLicenseWithMedia = MutableStateFlow<LicenseWithMedia?>(null)
    val localLicenseWithMedia: StateFlow<LicenseWithMedia?> = _localLicenseWithMedia

    private val _localRemarks = MutableStateFlow<List<RemarkEntity>?>(null)
    val localRemarks: StateFlow<List<RemarkEntity>?> = _localRemarks

    private val _userId = MutableStateFlow<Int?>(null)
    val userId: StateFlow<Int?> = _userId

    suspend fun saveLicense(license: LicenseEntity): Long {
        return withContext(Dispatchers.IO) {
            try {
                val licenseId = licenseDao.insertLicense(license)
                Log.d("LICENSE_SAVE", "Licencia guardada con ID: $licenseId")
                licenseId
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar licencia: ${e.message}", e)
                throw e
            }
        }
    }

    suspend fun saveMedia(media: Media, licenseId: Long) {
        withContext(Dispatchers.IO) {
            try {
                val mediaEntities = listOf(
                    MediaEntity(
                        id = 0,
                        name = "image",
                        value = media.image.base64,
                        mime = media.image.mime,
                        license_id = licenseId.toInt()
                    ),
                    MediaEntity(
                        id = 0,
                        name = "firma",
                        value = media.firma.base64,
                        mime = media.firma.mime,
                        license_id = licenseId.toInt()
                    )
                )

                licenseDao.insertMedia(mediaEntities)
                Log.d("MEDIA_SAVE", "Media guardada exitosamente para licenseId: $licenseId")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar media: ${e.message}", e)
                throw e
            }
        }
    }

    suspend fun saveRemarks(remarks: List<RemarkEntity>) {
        withContext(Dispatchers.IO) {
            try {
                licenseDao.insertRemarks(remarks)
                Log.d("REMARKS_SAVE", "Remarks guardados exitosamente: ${remarks.size}")
            } catch (e: Exception) {
                Log.e("ERROR", "Error al guardar remarks: ${e.message}", e)
                throw e
            }
        }
    }

    fun loadLocalLicense(userId: Int?) {
        viewModelScope.launch {
            licenseDao.getLicenseWithMedia(userId.toString()).collect { licenseWithMedia ->
                _localLicenseWithMedia.value = licenseWithMedia
                Log.e("LOCAL_LICENSE", "Licencia cargada: ${licenseWithMedia?.license?.nombre}")
                Log.e("LOCAL_MEDIA", "Media cargada: ${licenseWithMedia?.media?.size ?: 0} elementos")
            }
        }
    }

    fun getIdUser() {
        viewModelScope.launch {
            val userId = licenseDao.getUserId()
            _userId.value = userId
        }
    }


    fun loadLocalRemarks(licenseId: Int) {
        viewModelScope.launch {
            licenseDao.getRemarksByLicenseId(licenseId).collect { remarks ->
                _localRemarks.value = remarks
                Log.e("LOCAL_REMARKS", "Remarks cargadas: ${remarks.size} elementos")
            }
        }
    }

    suspend fun resetDatabaseCompletely() {
        // Borra todas las tablas
        licenseDao.deleteAllRemarks()
        licenseDao.deleteAllMedia()
        licenseDao.deleteAllLicenses()
        licenseDao.deleteAllUsers()

        // Reinicia autoincrementos
        licenseDao.resetRemarksAutoIncrement()
        licenseDao.resetMediaAutoIncrement()
        licenseDao.resetLicenseAutoIncrement()
        licenseDao.resetUserAutoIncrement()
    }

    class LicenseViewModelFactory(private val database: AppDatabase) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LicenseViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return LicenseViewModel(database.licenseDao()) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
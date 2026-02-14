package com.ifd.scr.licenciafederaldigital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.dao.UserDao
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PinViewModel(private val userDao: UserDao) : ViewModel() {

    // ✅ MODIFICAR: Debe retornar el ID del usuario insertado
    suspend fun insertInitialUser(user: UserEntity): Long {
        return withContext(Dispatchers.IO) {
            userDao.insertUser(user)
        }
    }

    fun updatePin(userId: Int, newPin: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDao.updatePin(userId, newPin)
        }
    }

    suspend fun loginWithPin(pin: String): UserEntity? {
        return withContext(Dispatchers.IO) {
            userDao.loginWithPin(pin)
        }
    }

    suspend fun getUser(): UserEntity? {
        return withContext(Dispatchers.IO) {
            userDao.getUser()
        }
    }
}

class AddPinViewModelFactory(private val database: AppDatabase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PinViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PinViewModel(database.userDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
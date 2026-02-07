package com.ifd.scr.licenciafederaldigital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ifd.scr.licenciafederaldigital.data.database.AppDatabase
import com.ifd.scr.licenciafederaldigital.data.database.dao.UserDao
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PinViewModel(
    private val userDao: UserDao
) : ViewModel() {
    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()

    fun updatePin(newPin: String) {
        _pin.value = newPin
    }

    fun insertInitialUser(userInfo:UserEntity) {
        viewModelScope.launch {
            userDao.insertUser(userInfo)
        }
    }
}

class AddPinViewModelFactory(
    private val database: AppDatabase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PinViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PinViewModel(database.userDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
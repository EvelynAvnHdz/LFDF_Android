package com.ifd.scr.licenciafederaldigital.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getUser(): UserEntity?

    //Login por PIN
    @Query("SELECT * FROM user WHERE pin = :pin LIMIT 1")
    suspend fun loginWithPin(pin: String): UserEntity?

    @Query("SELECT * FROM user LIMIT 1")
    suspend fun pinDao(): UserEntity?

    //Actualizar PIN
    @Query("UPDATE user SET pin = :newPin WHERE id = :userId")
    suspend fun updatePin(userId: Int, newPin: String)

    //Borrar usuario (reset total)
    @Query("DELETE FROM user")
    suspend fun deleteUser()
}

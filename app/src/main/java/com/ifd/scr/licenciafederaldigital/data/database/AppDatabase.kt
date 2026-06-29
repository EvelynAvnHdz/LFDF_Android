package com.ifd.scr.licenciafederaldigital.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ifd.scr.licenciafederaldigital.data.database.dao.LicenseDao
import com.ifd.scr.licenciafederaldigital.data.database.dao.UserDao
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.MediaEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.UserEntity

// 🔐 IMPORTS SQLCIPHER
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        UserEntity::class,
        LicenseEntity::class,
        RemarkEntity::class,
        MediaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun licenseDao(): LicenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                SQLiteDatabase.loadLibs(context)


                val passphrase: ByteArray =
                    SQLiteDatabase.getBytes("LicenciaFederalDigitalFerroviaria2026".toCharArray())

                val factory = SupportFactory(passphrase)

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sct_ferroviaria.db"
                )
                    .openHelperFactory(factory)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}

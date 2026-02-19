package com.ifd.scr.licenciafederaldigital.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.ifd.scr.licenciafederaldigital.data.database.entity.LicenseEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.MediaEntity
import com.ifd.scr.licenciafederaldigital.data.database.entity.RemarkEntity
import com.ifd.scr.licenciafederaldigital.data.database.relation.LicenseWithMedia
import com.ifd.scr.licenciafederaldigital.data.database.relation.LicenseWithRemarks
import kotlinx.coroutines.flow.Flow

@Dao
interface LicenseDao {


    @Upsert
    suspend fun insertLicense(license: LicenseEntity): Long

    @Query("SELECT * FROM licenses WHERE user_id = :userId LIMIT 1")
    suspend fun getLicenseByUser(userId: Int): LicenseEntity?

    @Query("DELETE FROM licenses WHERE user_id = :userId")
    suspend fun deleteLicenseByUser(userId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemarks(remarks: List<RemarkEntity>)

    @Query("DELETE FROM remarks WHERE license_id = :licenseId")
    suspend fun deleteRemarksByLicense(licenseId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: List<MediaEntity>)

    @Query("DELETE FROM media WHERE license_id = :licenseId")
    suspend fun deleteMediaByLicense(licenseId: Int)


    @Transaction
    @Query("SELECT * FROM licenses WHERE user_id = :userId LIMIT 1")
    suspend fun getLicenseWithRemarks(userId: Int): LicenseWithRemarks?

    @Query("SELECT * FROM remarks WHERE license_id = :licenseId")
    fun getRemarksByLicenseId(licenseId: Int): Flow<List<RemarkEntity>>

    @Transaction
    @Query("""
    SELECT 
        l.*,
        m.id as media_id,
        m.name as media_title,
        m.value as media_url,
        m.mime as media_type
    FROM licenses l
    LEFT JOIN media m ON l.id = m.license_id
    WHERE l.user_id = :userId
    LIMIT 1
""")
    fun getLicenseWithMedia(userId: String): Flow<LicenseWithMedia?>

    @Query("DELETE FROM licenses")
    suspend fun deleteAll()

    @Query("DELETE FROM sqlite_sequence WHERE name='licenses'")
    suspend fun resetAutoIncrement()

    // Licenses
    @Query("DELETE FROM licenses")
    suspend fun deleteAllLicenses()

    @Query("DELETE FROM sqlite_sequence WHERE name='licenses'")
    suspend fun resetLicenseAutoIncrement()

    // Media
    @Query("DELETE FROM media")
    suspend fun deleteAllMedia()

    @Query("DELETE FROM sqlite_sequence WHERE name='media'")
    suspend fun resetMediaAutoIncrement()

    // Remarks
    @Query("DELETE FROM remarks")
    suspend fun deleteAllRemarks()

    @Query("DELETE FROM sqlite_sequence WHERE name='remarks'")
    suspend fun resetRemarksAutoIncrement()

    // User
    @Query("DELETE FROM user")
    suspend fun deleteAllUsers()

    @Query("DELETE FROM sqlite_sequence WHERE name='user'")
    suspend fun resetUserAutoIncrement()


    @Query("SELECT id FROM USER LIMIT 1")
    suspend fun getUserId(): Int?


}

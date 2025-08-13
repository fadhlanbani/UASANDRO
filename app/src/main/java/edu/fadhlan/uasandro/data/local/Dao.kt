package edu.fadhlan.uasandro.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicantDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(applicant: ApplicantEntity)

    @Query("SELECT * FROM applicants ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ApplicantEntity>>

    @Query("SELECT * FROM applicants ORDER BY createdAt DESC")
    suspend fun getAll(): List<ApplicantEntity>

    @Query("SELECT * FROM applicants WHERE nik = :nik LIMIT 1")
    suspend fun findByNik(nik: String): ApplicantEntity?
}

@Dao
interface ContractDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contract: ContractEntity)

    @Update
    suspend fun update(contract: ContractEntity)

    @Query("SELECT * FROM contracts ORDER BY startDate DESC")
    fun observeAll(): Flow<List<ContractEntity>>

    @Query("SELECT * FROM contracts WHERE applicantNik = :nik ORDER BY startDate DESC")
    fun observeByNik(nik: String): Flow<List<ContractEntity>>

    @Delete
    suspend fun delete(contract: ContractEntity)

    @Query("DELETE FROM contracts WHERE id = :id")
    suspend fun deleteById(id: Int)
}



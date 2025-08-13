package edu.fadhlan.uasandro.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applicants")
data class ApplicantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val nik: String,
    val nim: String,
    val gpa: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val applicantNik: String,
    val institution: String,
    val startDate: Long,
    val endDate: Long,
    val status: String
)



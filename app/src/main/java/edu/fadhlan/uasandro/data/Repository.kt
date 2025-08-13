package edu.fadhlan.uasandro.data

import android.content.Context
import edu.fadhlan.uasandro.BuildConfig
import edu.fadhlan.uasandro.data.local.AppDatabase
import edu.fadhlan.uasandro.data.local.ApplicantEntity
import edu.fadhlan.uasandro.data.local.ContractEntity
import edu.fadhlan.uasandro.data.remote.PddiktiApiClient
import edu.fadhlan.uasandro.data.remote.StudentResponse
import kotlinx.coroutines.flow.Flow

class Repository(private val appContext: Context) {

    private val db = AppDatabase.get(appContext)

    fun observeApplicants(): Flow<List<ApplicantEntity>> = db.applicantDao().observeAll()
    fun observeContracts(): Flow<List<ContractEntity>> = db.contractDao().observeAll()

    suspend fun addOrUpdateContract(contract: ContractEntity) {
        db.contractDao().insert(contract)
    }

    suspend fun deleteContract(contract: ContractEntity) {
        db.contractDao().delete(contract)
    }

    suspend fun deleteContractById(id: Int) {
        db.contractDao().deleteById(id)
    }

    suspend fun registerApplicant(name: String, nik: String, nim: String, gpa: Double): String {
        if (nik.length != 16) return "NIK harus 16 digit"
        if (gpa < 0.0 || gpa > 4.0) return "IPK tidak valid"

        val student = if (BuildConfig.USE_PDDIKTI) {
            try {
                // Verify NIM via PDDikti when available
                PddiktiApiClient.service.getStudentByNim(nim)
            } catch (e: Exception) { null }
        } else null

        db.applicantDao().insert(
            ApplicantEntity(
                name = name,
                nik = nik,
                nim = nim,
                gpa = gpa
            )
        )

        return if (!BuildConfig.USE_PDDIKTI) {
            "Pendaftaran berhasil (verifikasi NIM dimatikan)"
        } else if (student?.nim == nim) {
            "Pendaftaran berhasil dan NIM terverifikasi di PDDikti"
        } else if (student == null) {
            "Pendaftaran berhasil (gagal menghubungi PDDikti)"
        } else {
            "Pendaftaran berhasil (NIM tidak ditemukan di PDDikti)"
        }
    }

    suspend fun verifyNimWithPddikti(nim: String): String {
        if (!BuildConfig.USE_PDDIKTI) {
            return "Verifikasi NIM dimatikan."
        }
        return try {
            val resp: StudentResponse = PddiktiApiClient.service.getStudentByNim(nim)
            if (resp.nim.equals(nim, ignoreCase = true)) {
                val name = resp.nama?.ifBlank { "(tanpa nama)" } ?: "(tanpa nama)"
                val pt = resp.perguruanTinggi?.ifBlank { "(tanpa PT)" } ?: "(tanpa PT)"
                "NIM terverifikasi: $name, $pt"
            } else {
                "NIM tidak ditemukan/berbeda di PDDikti"
            }
        } catch (e: retrofit2.HttpException) {
            "PDDikti HTTP ${e.code()}: ${e.message()}"
        } catch (e: java.net.SocketTimeoutException) {
            "PDDikti timeout. Coba lagi."
        } catch (e: java.net.UnknownHostException) {
            "Tidak ada koneksi internet atau host PDDikti tidak terjangkau."
        } catch (e: Exception) {
            "Gagal menghubungi PDDikti: ${e.localizedMessage ?: e::class.java.simpleName}"
        }
    }
}

object RepositoryProvider {
    fun provide(context: Context): Repository = Repository(context.applicationContext)
}



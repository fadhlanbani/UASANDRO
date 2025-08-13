package edu.fadhlan.uasandro.tracking

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.fadhlan.uasandro.data.RepositoryProvider
import edu.fadhlan.uasandro.data.local.ContractEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class ContractFormViewModel(private val appContext: Context) : ViewModel() {
    private val repository = RepositoryProvider.provide(appContext)

    private val _snackbarMessage = MutableLiveData<String>()
    val snackbarMessage: LiveData<String> = _snackbarMessage

    fun verifyNim(nim: String) {
        viewModelScope.launch {
            _snackbarMessage.value = repository.verifyNimWithPddikti(nim)
        }
    }

    fun saveContract(nik: String, institution: String, startDateText: String, endDateText: String) {
        viewModelScope.launch {
            val df = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val startMillis = runCatching { df.parse(startDateText)?.time }.getOrNull() ?: 0L
            val endMillis = runCatching { df.parse(endDateText)?.time }.getOrNull() ?: 0L
            if (startMillis <= 0L || endMillis <= 0L || endMillis < startMillis) {
                _snackbarMessage.value = "Tanggal tidak valid"
                return@launch
            }
            repository.addOrUpdateContract(
                ContractEntity(
                    id = 0,
                    applicantNik = nik,
                    institution = institution,
                    startDate = startMillis,
                    endDate = endMillis,
                    status = "Aktif"
                )
            )
            _snackbarMessage.value = "Kontrak disimpan"
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ContractFormViewModel(context.applicationContext) as T
            }
        }
    }
}



package edu.fadhlan.uasandro.tracking

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import edu.fadhlan.uasandro.data.RepositoryProvider
import edu.fadhlan.uasandro.data.local.ContractEntity
import kotlinx.coroutines.launch

class TrackingViewModel(private val appContext: Context) : ViewModel() {
    private val repository = RepositoryProvider.provide(appContext)

    val contracts: LiveData<List<ContractEntity>> = repository.observeContracts().asLiveData()

    fun addMockContract() {
        viewModelScope.launch {
            repository.addOrUpdateContract(
                ContractEntity(
                    id = 0,
                    applicantNik = "1234567890123456",
                    institution = "Perusahaan X",
                    startDate = System.currentTimeMillis(),
                    endDate = System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 365),
                    status = "Aktif"
                )
            )
        }
    }

    fun completeContract(item: ContractEntity) {
        viewModelScope.launch {
            repository.addOrUpdateContract(
                item.copy(status = "Selesai")
            )
        }
    }

    fun deleteContract(item: ContractEntity) {
        viewModelScope.launch {
            repository.deleteContract(item)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TrackingViewModel(context.applicationContext) as T
            }
        }
    }
}



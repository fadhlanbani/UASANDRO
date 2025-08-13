package edu.fadhlan.uasandro.registration

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.fadhlan.uasandro.data.RepositoryProvider
import kotlinx.coroutines.launch

class RegistrationViewModel(private val appContext: Context) : ViewModel() {

    private val repository = RepositoryProvider.provide(appContext)

    private val _snackbarMessage = MutableLiveData<String>()
    val snackbarMessage: LiveData<String> = _snackbarMessage
    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    fun submitRegistration(nama: String, nik: String, nim: String, ipk: Double) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.registerApplicant(nama, nik, nim, ipk)
            _snackbarMessage.value = result
            _loading.value = false
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return RegistrationViewModel(context.applicationContext) as T
            }
        }
    }
}



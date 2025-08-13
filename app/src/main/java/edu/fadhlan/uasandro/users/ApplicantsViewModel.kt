package edu.fadhlan.uasandro.users

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import edu.fadhlan.uasandro.data.RepositoryProvider
import edu.fadhlan.uasandro.data.local.ApplicantEntity

class ApplicantsViewModel(private val appContext: Context) : ViewModel() {
    private val repository = RepositoryProvider.provide(appContext)

    val applicants: LiveData<List<ApplicantEntity>> = repository.observeApplicants().asLiveData()

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ApplicantsViewModel(context.applicationContext) as T
            }
        }
    }
}



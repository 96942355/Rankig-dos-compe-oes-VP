package com.aistudio.santrirank.mcdfbx.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aistudio.santrirank.mcdfbx.data.SantriRepository

class SantriViewModelFactory(
    private val application: Application,
    private val repository: SantriRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(SantriRankViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
        }
        return SantriRankViewModel(application, repository) as T
    }
}

fun Context.santriViewModelFactory(): SantriViewModelFactory =
    SantriViewModelFactory(applicationContext as Application, SantriRepository.getInstance(this))

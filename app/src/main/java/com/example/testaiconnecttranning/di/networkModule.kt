package com.example.testaiconnecttranning.di

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.netlib.di.HvostNetLib
import com.example.testaiconnecttranning.data.ServiceClassifierImpl
import com.example.testaiconnecttranning.domain.UseCase
import com.example.testaiconnecttranning.presentation.viewModel.ViewModelAppointment
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val networkModule = module {
    single {
        HvostNetLib(
            context = androidContext(),
            baseUrl = "http://frens-project.tech:8090/api/"
        )
    }
    factory {
        UseCase(
            get()
        ){
            ServiceClassifierImpl(context = androidContext())
        }
    }
    viewModel{ ViewModelAppointment(get()) }
}
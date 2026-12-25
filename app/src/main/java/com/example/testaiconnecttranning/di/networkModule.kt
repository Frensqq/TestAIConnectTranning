package com.example.testaiconnecttranning.di

import com.example.netlib.di.HvostNetLib
import com.example.testaiconnecttranning.data.ServiceClassifierImpl
import com.example.testaiconnecttranning.domain.UseCase
import org.koin.android.ext.koin.androidContext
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

}
package com.example.testaiconnecttranning.domain

import com.example.netlib.di.HvostNetLib
import com.example.netlib.domain.models.AuthRequest
import com.example.netlib.domain.models.UpdateAppointment

class UseCase(
    private val lib: HvostNetLib,
    serviceClassifierFactory: () -> ServiceClassifier
) {

    private val _classify = lazy(serviceClassifierFactory)
    val classify by _classify


    suspend fun login() = lib.authRepository.auth(
        AuthRequest("demo@hvost.local", "Demo2027!")
    )

    suspend fun getService() = lib.catalogRepository.getService()
    suspend fun getPets() = lib.petRepository.getPets()
    suspend fun getDoctors(serviceId: String) = lib.catalogRepository.doctorsForService(serviceId =serviceId )
    suspend fun getSlots(doctorId: String, date: String) = lib.appointmentRepository.getSlots(doctorId = doctorId, date = date)

    suspend fun postAppointment(
        pet: String,
        doctor: String,
        service: String,
        start: String,
        comment: String
    ) = lib.appointmentRepository
        .postAppointments(
            UpdateAppointment(
                pet = pet,
                doctor = doctor,
                service =  service,
                start = start,
                comment = comment
            )
        )

    fun classify(text: String): Pair<String, Float>? = classify.classifier(text = text)

    fun close() {
        if (_classify.isInitialized()) classify.close()
    }
}
package com.example.testaiconnecttranning.presentation.viewModel

import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.netlib.domain.models.Doctor
import com.example.netlib.domain.models.NetworkResult
import com.example.netlib.domain.models.Pet
import com.example.netlib.domain.models.Service
import com.example.netlib.domain.models.Slot
import com.example.testaiconnecttranning.domain.UseCase
import com.example.testaiconnecttranning.presentation.state.StateAppointment
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.code

class ViewModelAppointment(private val use: UseCase): ViewModel() {

    private val _state = mutableStateOf(StateAppointment())

    val state: StateAppointment get() = _state.value

    private var classifyJob: Job? = null

    private val classifyMutex = Mutex()

    private val serviсeName = mapOf(
        "exam" to "Осмотр",
        "tests" to "Анализы",
        "dental" to "Стоматология",
        "grooming" to "Груминг",
        "vaccine" to "Вакцинация",
    )

    fun updateState(newState: StateAppointment){
        _state.value = newState
    }


    init {
        loadData()
    }

    private fun errorMessage(result: NetworkResult<*>): String = when (result) {
        is NetworkResult.Success -> ""
        is NetworkResult.Error -> result.errorResponse.message
        is NetworkResult.ErrorSerialization -> result.message ?: "Нет ответа"
        NetworkResult.NoInternet -> "Нет подключения к интернету"
        NetworkResult.Timeout -> "Таймаут подключения"
    }

    private fun loadData() = viewModelScope.launch {
        updateState(state.copy(isLoading = true))
        val login = use.login()
        if (login !is NetworkResult.Success) {
            updateState(state.copy(isLoading = false, message = errorMessage(login)))
            return@launch
        }

        val servicesResult = use.getService()
        val petsResult = use.getPets()

        val services = (servicesResult as? NetworkResult.Success)?.data?.items.orEmpty()
        val pets = (petsResult as? NetworkResult.Success)?.data?.items.orEmpty()
        val error = if (servicesResult !is NetworkResult.Success) errorMessage(servicesResult)
        else if (petsResult !is NetworkResult.Success) errorMessage(petsResult) else ""

        updateState(state.copy(services = services, pets = pets, isLoading = false, message = error))
    }

    override fun onCleared() {
        use.close()
        super.onCleared()
    }



    fun onTextChanged(text: String) {
        updateState(state.copy(text = text, suggestedService = null, suggestedServiceName = null, probability = 0f, message = ""))
        classifyJob?.cancel()
        if (text.isNotBlank()) {
            classifyJob = viewModelScope.launch {
                delay(400)
                classify(text)
            }
        }
    }

    private suspend fun classify(text: String) {
        if (text.isBlank()) return
        try {
            val result = withContext(Dispatchers.Default) {
                classifyMutex.withLock { use.classify(text) }
            }
            if (state.text != text) return
            val service = result?.let { pair -> state.services.firstOrNull { it.code == pair.first } }
            val newState = if (result != null && service != null) {
                state.copy(suggestedService = service, suggestedServiceName = service.name, probability = result.second, message = "")
            } else if (result != null) {
                state.copy(
                    suggestedService = null,
                    suggestedServiceName = serviсeName[result.first] ?: result.first,
                    probability = result.second,
                    message = ""
                )
            } else {
                state.copy(suggestedService = null, suggestedServiceName = null, message = "Подсказка не найдена.")
            }
            updateState(newState)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            updateState(state.copy(suggestedService = null, suggestedServiceName = null, message = "Модель недоступна."))
        }
    }

    fun onSelectService(service: Service) {
        updateState(state.copy(
            selectedService = service,
            doctors = emptyList(),
            selectedDoctor = null,
            slots = emptyList(),
            selectedSlot = null,
            isLoading = true,
            message = ""
        ))
        loadDoctors(service.id)
    }

    fun onChangeAutoState(autoChange: Boolean) {
        updateState(state.copy(
            autoChange = autoChange
        ))
    }


    fun onSelectPet(pet: Pet) {
        updateState(state.copy(selectedPet = pet))
    }

    private fun loadDoctors(serviceId: String) = viewModelScope.launch {

        val result = use.getDoctors(serviceId)
        val newState = if (result is NetworkResult.Success) {
            state.copy(
                doctors = result.data.items,
                selectedDoctor = null,
                slots = emptyList(),
                selectedSlot = null,
                isLoading = false,
                message = if (result.data.items.isEmpty()) "Врачи не найдены." else ""
            )
        } else {
            state.copy(isLoading = false, message = errorMessage(result))
        }
        updateState(newState)
    }

    fun onSelectDoctor(doctor: Doctor) {
        updateState(state.copy(selectedDoctor = doctor, slots = emptyList(), selectedSlot = null))
    }

    fun onDateChanged(date: String) {
        updateState(state.copy(date = date, slots = emptyList(), selectedSlot = null))
    }

    fun loadSlots() = viewModelScope.launch {
        updateState(state.copy(isLoading = true, message = ""))
        val result = use.getSlots(state.selectedDoctor?.id ?:"", state.date)
        val newState = if (result is NetworkResult.Success) {
            val slots = result.data.slots.filter { it.free }
            state.copy(
                slots = slots,
                selectedSlot = null,
                isLoading = false,
                message = if (slots.isEmpty()) "Свободного времени нет." else ""
            )
        } else {
            state.copy(isLoading = false, message = errorMessage(result))
        }
        updateState(newState)
    }

    fun updateSelectSlot(slot: Slot) {
        updateState(state.copy(selectedSlot = slot))
    }

    fun postAppointmentView() = viewModelScope.launch {
        updateState(state.copy(isLoading = true, message = "Загрузка"))
        val petId = state.selectedPet?.id ?: return@launch
        val doctorId = state.selectedDoctor?.id ?: return@launch
        val serviceId = state.selectedService?.id ?: return@launch
        val start = state.selectedSlot?.start ?: return@launch
        val result = use.postAppointment(petId, doctorId, serviceId, start, "")
        val newState = if (result is NetworkResult.Success) {
            state.copy(isLoading = false, message = "Запись создана.")
        } else {
            state.copy(isLoading = false, message = "Запись не создана.")
        }
        updateState(newState)
    }
}
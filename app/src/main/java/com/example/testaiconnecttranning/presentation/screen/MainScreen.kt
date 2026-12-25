package com.example.testaiconnecttranning.presentation.screen

import android.app.DatePickerDialog
import android.icu.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.example.testaiconnecttranning.presentation.ui.dimensions.Dimensions
import com.example.testaiconnecttranning.presentation.viewModel.ViewModelAppointment
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MainScreen(viewModel: ViewModelAppointment){
    val state = viewModel.state
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

    LaunchedEffect(state.date, state.selectedDoctor) {
        if(state.selectedDoctor != null && state.date.isNotBlank())
            viewModel.loadSlots()
    }


    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimensions.screenPadding)
    ) {
        Text("Записаться к ветеринару")
        Text("Выберите питомца")

        ChipsRow{
            state.pets.forEach { pet ->
                defaultButton(state.selectedPet == pet, {viewModel.onSelectPet(pet)}, pet.name)
            }
        }

        OutlinedTextField(
            value = state.text,
            onValueChange = {viewModel.onTextChanged(text = it)},
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Введите запрос")
            }
        )


        if (state.suggestedServiceName != null){
            Text("Подобранная услуга - ${state.suggestedServiceName} - ${state.probability}%",
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            if (state.suggestedService == null) {
                Text("Каталог услуг не загружен.")
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = {
                state.suggestedService?.let(viewModel::onSelectService)
                viewModel.onChangeAutoState(true)
            }, enabled = state.suggestedService != null

            ) {
                Text("Подходит")
            }

            Button(onClick = {
                viewModel.onChangeAutoState(!state.autoChange)
            }) {
                Text("Выбрать в ручную")
            }
        }

        if (!state.autoChange) {
            ChipsRow {
                state.services.forEach { service ->
                    defaultButton(
                        state.selectedService == service,
                        { viewModel.onSelectService(service) },
                        service.name
                    )
                }
            }
        }

        if (state.selectedService!=null){
            Text("Выбранная услуга: ${state.selectedService.name}")
        }

        if (state.doctors.isNotEmpty()) {
            Text("Выберите врача")
            ChipsRow {
                state.doctors.forEach { doctor ->
                    defaultButton(state.selectedDoctor == doctor, { viewModel.onSelectDoctor(doctor) }, "${doctor.name} · ${doctor.specialty}")
                }
            }
        }

        if(state.selectedDoctor != null) {
            Text("Дата")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.min),
                modifier = Modifier.background(MaterialTheme.colorScheme.primary)
                    .padding(Dimensions.min)
                    .clickable {

                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val selected = java.util.Calendar.getInstance().apply {
                                    set(year, month, day)
                                }
                                val formatted = SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    Locale.US
                                ).format(selected.time).uppercase(Locale.US)

                                viewModel.onDateChanged(formatted)
                            },
                            calendar.get(java.util.Calendar.YEAR),
                            calendar.get(java.util.Calendar.MONTH),
                            calendar.get(java.util.Calendar.DAY_OF_MONTH)
                        ).show()
                    }
            ) {
                Text(if (state.date.isBlank()) "Выберите дату" else state.date, color = Color.White)
            }
            ChipsRow {

                state.slots.forEach { slot ->


                    defaultButton(state.selectedSlot == slot, { viewModel.updateSelectSlot(slot) }, slot.time)
                }
            }
            Button(
                onClick = { viewModel.postAppointmentView() },
                enabled = !state.isLoading && state.selectedSlot != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Записаться") }
        }


        if (state.isLoading) Text("Загрузка")
        if (state.message.isNotBlank()) Text(state.message)
    }

}


@Composable
private fun defaultButton(selected: Boolean, onClick: () -> Unit, text: String) {
    val background = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary

    Box(
        modifier = Modifier
            .background(background)
            .clickable(onClick = onClick)
    ) {
        Text(text, color = content)
    }
}


@Composable
private fun ChipsRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.min),
        content = content
    )
}

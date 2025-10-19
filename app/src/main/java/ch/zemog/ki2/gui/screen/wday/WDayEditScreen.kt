package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.ui_state.wdays.WDayEditUIState
import ch.zemog.ki2.gui.viewmodel.wdays.WDayEditViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun WDaysEditScreen(
    id: Int,
){
    val vm: WDayEditViewModel = viewModel(factory = WDaysViewModelFactory{ WDayEditViewModel(Graph.wdayRepo) } )
    var state = vm.uiState

    when {
        state.loading -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
            Text(text = "Loading...")
        }

        state.error != null -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "ERROR: ${state.error}")
        }

        else ->
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WDayForm(
    state: WDayEditUIState,
    vm: WDayEditViewModel
){
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        var showDatePicker by remember { mutableStateOf(false) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )

        if(showDatePicker){
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if(datePickerState.selectedDateMillis != null){
                                val propertyName = WDay::class.members.first { it.name == "date" }.name
                                val value = Instant.ofEpochMilli(datePickerState.selectedDateMillis!!)
                                    .atZone(ZoneId.systemDefault()).toLocalDate().toString()
                                vm.editWDayProperty(propertyName, value)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text(text = "Confirm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(text = "Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        // Row 1 : Date picker
        Row(){
            OutlinedTextField(
                value = state.wday?.date.toString(),
                onValueChange = {},
                readOnly = true,
                label = { Text(text = "Date") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { showDatePicker = true } ) { Text(text = "Pick date") }
        }

        // Row 2: Kid and Price dropdown lists
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){

        }
    }
}
package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.R
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.ui_state.wdays.WDayEditUIState
import ch.zemog.ki2.gui.viewmodel.wdays.WDayEditViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import ch.zemog.ki2.gui.widget.Ki2DatePicker
import ch.zemog.ki2.gui.widget.Ki2DropdownSelector
import ch.zemog.ki2.gui.widget.Ki2TimePicker
import ch.zemog.ki2.gui.widget.TopBar
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WDaysEditScreen(
    id: Int,
    onBackNavClicked: () -> Unit = {}
){
    val vm: WDayEditViewModel = viewModel(factory = WDaysViewModelFactory{ WDayEditViewModel(Graph.wdayRepo) } )
    val state = vm.uiState

    // Load the wday
    LaunchedEffect(id) {
        vm.load(id)
        vm.loadKids()
        vm.loadPrices()
    }

    val title = if(id == 0) "Create ${Screen.EditWDay.title}" else "Edit ${Screen.EditWDay.title}"

    Scaffold(
        topBar = { TopBar(
            title = title,
            onBackNavClicked = { onBackNavClicked() }
        ) },
        floatingActionButton = {
            if (!state.loading && (state.error == null || state.error == "")) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                    onClick = {
                        vm.save { onBackNavClicked() }
                    },
                    backgroundColor = colorResource(R.color.app_bar_color)
                ) {
                    Icon(
                        imageVector = if (id == 0) Icons.Rounded.Add else Icons.Rounded.Add,
                        contentDescription = if (id == 0) "Create" else "Save",
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        when {
            state.loading -> Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { CircularProgressIndicator() }

            state.error != null && state.error != "" -> Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { Text(text = "ERROR: ${state.error}") }

            else -> WDayForm(
                modifier = Modifier.padding(innerPadding),
                state = state,
                vm = vm
            )
        }
    }
}

@Composable
fun WDayForm(
    modifier: Modifier,
    state: WDayEditUIState,
    vm: WDayEditViewModel
){
    val datePickerVisibility = remember { mutableStateOf(false) }
    val selectedDate = remember { mutableStateOf(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toLocalDate() )}

    // Update the date picker when the wday finished loading
    LaunchedEffect(state.wday?.date) {
        state.wday?.date?.let { selectedDate.value = it }
        state.wday?.kid?.id?.let { vm.updateKidId(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Row 1: Date picker
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly
        ){
            Ki2DatePicker(
                visible = datePickerVisibility.value,
                onVisibleChange = { datePickerVisibility.value = it },
                date = selectedDate.value,
                onDateChange = { selectedDate.value = it },
                onConfirm = {
                    vm.updateDate(selectedDate.value as LocalDate)
                }
            )
            OutlinedTextField(
                modifier = Modifier
                    .width(300.dp)
                    .clickable(onClick = { datePickerVisibility.value = true }),
                value = selectedDate.value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")).toString(),
                onValueChange = { },
                readOnly = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { datePickerVisibility.value = true }
            ) {
                Icon(
                    imageVector = Icons.Rounded.DateRange,
                    contentDescription = "Pick a date"
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Row 2: Kid and price selectors
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Ki2DropdownSelector(
                defaultLabel = "Please select a kiddo",
                values = state.availableKids.associate { kid -> kid.id to kid.name },
                selectedId = state.kidId,
                onSelected = { vm.updateKidId(it) }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Ki2DropdownSelector(
                defaultLabel = "Please select a price",
                values = state.availablePrices.associate { price -> price.id to price.label },
                selectedId = state.priceId,
                onSelected = { vm.updatePriceId(it) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Row 3: Arrival and departure times
        TimeSlotRow(
            slotIndex = 0,
            initialArrival = state.slots.getOrNull(0)?.arrival?.takeIf { it.isNotEmpty() }?.let { LocalTime.parse(it) },
            initialDeparture = state.slots.getOrNull(0)?.departure?.takeIf { it.isNotEmpty() }?.let { LocalTime.parse(it) },
            onArrivalChange = { vm.updateTime(0, it, true) },
            onDepartureChange = { vm.updateTime(0, it, false) },
            showDeleteButton = false,
            showAddButton = state.id == 0,
            onAdd = { vm.addSlot() },
            onDelete = { }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Additional rows: added timeslots
        for (i in 1 until state.slots.size){
            val slot = state.slots[i]
            TimeSlotRow(
                slotIndex = i,
                initialArrival = slot.arrival.takeIf { it.isNotEmpty() }?.let { LocalTime.parse(it) },
                initialDeparture = slot.departure.takeIf { it.isNotEmpty() }?.let { LocalTime.parse(it) },
                onArrivalChange = { vm.updateTime(i, it, true) },
                onDepartureChange = { vm.updateTime(i, it, false) },
                showDeleteButton = true,
                showAddButton = false,
                onAdd = { },
                onDelete = { vm.removeSlot(i) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }


    }
}

@Composable
fun TimeSlotRow(
    slotIndex: Int,
    initialArrival: LocalTime?,
    initialDeparture: LocalTime?,
    onArrivalChange: (LocalTime) -> Unit,
    onDepartureChange: (LocalTime) -> Unit,
    showDeleteButton: Boolean,
    showAddButton: Boolean,
    onAdd: () -> Unit,
    onDelete: () -> Unit
) {
    var arrivalTimePickerVisibility by remember { mutableStateOf(false) }
    var departureTimePickerVisibility by remember { mutableStateOf(false) }
    var selectedArrivalTime by remember(initialArrival) { mutableStateOf(initialArrival) }
    var selectedDepartureTime by remember(initialDeparture) { mutableStateOf(initialDeparture) }

    Row(horizontalArrangement = Arrangement.SpaceEvenly) {
        Ki2TimePicker(
            visible = arrivalTimePickerVisibility,
            onVisibleChange = { arrivalTimePickerVisibility = it },
            time = selectedArrivalTime,
            onTimeChange = { selectedArrivalTime = it },
            onConfirm = { selectedArrivalTime?.let { onArrivalChange(it) } },
            onClick = { arrivalTimePickerVisibility = true }
        )

        Spacer(modifier = Modifier.width(16.dp))

        Ki2TimePicker(
            visible = departureTimePickerVisibility,
            onVisibleChange = { departureTimePickerVisibility = it },
            time = selectedDepartureTime,
            onTimeChange = { selectedDepartureTime = it },
            onConfirm = { selectedDepartureTime?.let { onDepartureChange(it) } },
            onClick = { departureTimePickerVisibility = true }
        )

        Spacer(modifier = Modifier.width(16.dp))

        when {
            showAddButton -> IconButton(
                onClick = onAdd,
                colors = IconButtonColors(
                    containerColor = colorResource(R.color.app_add_color),
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.Black
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    tint = Color.White,
                    contentDescription = "Add time slot"
                )
            }
            showDeleteButton -> IconButton(
                onClick = onDelete,
                colors = IconButtonColors(
                    containerColor = colorResource(R.color.app_rem_color),
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.Black
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    tint = Color.White,
                    contentDescription = "Delete time slot"
                )
            }
        }
    }
}
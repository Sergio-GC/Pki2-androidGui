package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Switch
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import ch.zemog.ki2.gui.widget.Ki2IconButton
import ch.zemog.ki2.gui.widget.Ki2OutlinedTextField
import ch.zemog.ki2.gui.widget.Ki2TimePicker
import ch.zemog.ki2.gui.widget.TopBar
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WDaysEditScreen(
    id: Int,
    onBackNavClicked: () -> Unit = {},
    onMenuClicked: () -> Unit = {}
){
    val vm: WDayEditViewModel = viewModel(factory = WDaysViewModelFactory{ WDayEditViewModel(Graph.wdayRepo) } )
    val state = vm.uiState

    // Load the wday
    LaunchedEffect(id) {
        vm.load(id)
        vm.loadKids()
        vm.loadPrices()
    }

    val title = if(id == 0) "${stringResource(R.string.action_create)} ${stringResource(Screen.EditWDay.titleResId)}" else "${stringResource(R.string.action_edit)} ${stringResource(Screen.EditWDay.titleResId)}"

    Scaffold(
        topBar = { TopBar(
            title = title,
            onBackNavClicked = { onBackNavClicked() },
            onMenuClicked = { onMenuClicked() }
        ) },
        floatingActionButton = {
            if (!state.loading && (state.error == null || state.error == "")) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                    onClick = {
                        vm.save { onBackNavClicked() }
                    },
                    backgroundColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        painter = if (id == 0) painterResource(R.drawable.ic_plus) else painterResource(R.drawable.ic_save),
                        contentDescription = if (id == 0) "Create" else "Save",
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        when {
            state.loading -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(text = stringResource(R.string.loading))
            }

            state.error != null && state.error != "" -> Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { Text(text = "ERROR: ${state.error}") }

            else -> WDayForm(
                modifier = Modifier.padding(innerPadding),
                state = state,
                vm = vm,
                id = id
            )
        }
    }
}

@Composable
fun WDayForm(
    modifier: Modifier,
    state: WDayEditUIState,
    vm: WDayEditViewModel,
    id: Int
){
    val datePickerVisibility = remember { mutableStateOf(false) }
    val selectedDate = remember { mutableStateOf(LocalDate.now() )}

    // Update the date picker when the wday finished loading or when state.date changes
    LaunchedEffect(state.wday?.date, state.date) {
        state.wday?.date?.let { selectedDate.value = it }
        state.wday?.kid?.id?.let { vm.updateKidId(it) }

        // For new WDays, use the date from state (which includes the remembered last date)
        if (id == 0 && state.date != null) {
            selectedDate.value = LocalDate.parse(state.date)
        }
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
            Ki2OutlinedTextField(
                modifier = Modifier.clickable(onClick = { datePickerVisibility.value = true }),
                label = { Text(text = stringResource(R.string.invoice_date)) },
                initialValue = selectedDate.value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")).toString(),
                readonly = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { datePickerVisibility.value = true }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_calendar),
                    contentDescription = "Pick a date"
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Row 2: Kid selector and siblings switch
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Ki2DropdownSelector(
                modifier = Modifier.weight(1f),
                defaultLabel = stringResource(R.string.kid_selection),
                values = state.availableKids.filter { kid ->  !kid.isDeleted }.associate { kid -> kid.id to kid.name },
                selectedId = state.kidId,
                onSelected = { vm.updateKidId(it) },
                label = { Text(text = stringResource(R.string.kid)) }
            )

            Spacer(modifier = Modifier.width(16.dp))

            // If we're in create mode, show the sibling switch, else hide it
            if (id == 0){
                Switch(
                    checked = state.includeSiblings,
                    onCheckedChange = {vm.updateIncludeSiblings(it)},
                    enabled = state.availableKids.find { kid ->  kid.id == state.kidId }?.siblings?.isNotEmpty() ?: false,
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row {
            Ki2DropdownSelector(
                modifier = Modifier.weight(1f),
                defaultLabel = stringResource(R.string.price_selection),
                values = state.availablePrices.filter { price ->  !price.isDeleted }.associate { price -> price.id to "${price.value} - ${price.label}" },
                selectedId = state.priceId,
                label = { Text(text = stringResource(R.string.price)) },
                onSelected = { vm.updatePriceId(it) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Row 4: Arrival and departure times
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
            showAddButton -> Ki2IconButton(
                buttonColor = MaterialTheme.colorScheme.tertiary,
                contentColor = Color.White,
                icon = painterResource(R.drawable.ic_plus),
                onClick = onAdd
            )
            showDeleteButton -> Ki2IconButton(
                buttonColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White,
                icon = painterResource(R.drawable.ic_trash),
                onClick = onDelete
            )
        }
    }
}
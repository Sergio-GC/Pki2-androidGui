package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.R
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.data.models.InvoiceSummary
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.ui_state.wdays.WDaysCalculationUIState
import ch.zemog.ki2.gui.viewmodel.wdays.WDayCalculationViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import ch.zemog.ki2.gui.widget.Ki2DatePicker
import ch.zemog.ki2.gui.widget.Ki2DropdownSelector
import ch.zemog.ki2.gui.widget.Ki2OutlinedTextField
import ch.zemog.ki2.gui.widget.TopBar
import java.time.format.DateTimeFormatter
import java.util.Dictionary

@Composable
fun WDayCalculationScreen(
    onBackNavClicked: () -> Unit,
    onMenuClicked: () -> Unit,
    onSuccess: (List<InvoiceSummary>) -> Unit
) {
    val vm: WDayCalculationViewModel = viewModel(factory = WDaysViewModelFactory{ WDayCalculationViewModel(Graph.wdayRepo) })
    val state = vm.uiState

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(Screen.CalculateWDays.titleResId),
                onBackNavClicked = onBackNavClicked,
                onMenuClicked = onMenuClicked
            )
        },
        floatingActionButton = {
            if(!state.loading && state.error == null){
                FloatingActionButton(
                    onClick = {
                        vm.calculate(onSuccess)
                    },
                    backgroundColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_calculator),
                        contentDescription = stringResource(R.string.screen_calculate),
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            WDayCalculationScreenContent(vm, state)
        }
    }
}

@Composable
fun WDayCalculationScreenContent(
    vm: WDayCalculationViewModel,
    state: WDaysCalculationUIState
){
    when {
        state.loading -> Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(text = stringResource(R.string.loading))
        }
        state.error != null -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) { Text(text = "ERROR: ${state.error}") }
        else -> WDayCalculationForm(vm, state)
    }
}

@Composable
fun WDayCalculationForm(
    vm: WDayCalculationViewModel,
    state: WDaysCalculationUIState
) {
    val fromDatePickerVisibility = remember { mutableStateOf(false) }
    val toDatePickerVisibility = remember { mutableStateOf(false) }
    var kidsMap: Map<Int, String> = mapOf(-1 to stringResource(R.string.invoice_calc_allkids))
    kidsMap = kidsMap.plus(state.kidList.filter { kid -> !kid.isDeleted }.associate { kid -> kid.id to "${kid.name} ${kid.lastName ?: ""}" })

    Card(
        modifier = Modifier
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Row 1: Kid selector
            Row {
                Ki2DropdownSelector(
                    defaultLabel = stringResource(R.string.wday_select_kid),
                    values = kidsMap,
                    selectedId = state.kidId,
                    onSelected = { id ->
                        vm.updateKidId(id)
                    }
                )
            }

            // Row 1.5: Include siblings switch with label
            Row(
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ){
                Text(
                    text = stringResource(R.string.invoice_siblings),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.width(16.dp))

                Switch(
                    checked = state.includeSiblings,
                    onCheckedChange = { vm.updateIncludeSiblings(it) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Rows 2 and 3 : Date selectors
            Column(
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            ) {
                // Start date
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Ki2DatePicker(
                        visible = fromDatePickerVisibility.value,
                        onVisibleChange = { fromDatePickerVisibility.value = it },
                        date = state.periodStart,
                        onDateChange = { vm.updatePeriod(it, true) },
                        onConfirm = {
                            fromDatePickerVisibility.value = false
                        }
                    )

                    Ki2OutlinedTextField(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = { fromDatePickerVisibility.value = true }),
                        initialValue = state.periodStart.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        readonly = true,
                        label = { Text(text = stringResource(R.string.wday_date) + " (${stringResource(R.string.invoice_from)})") }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { fromDatePickerVisibility.value = true }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar),
                            contentDescription = stringResource(R.string.wday_pick_date),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // End date
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Ki2DatePicker(
                        visible = toDatePickerVisibility.value,
                        onVisibleChange = { toDatePickerVisibility.value = it },
                        date = state.periodEnd,
                        onDateChange = { vm.updatePeriod(it, false) },
                        onConfirm = {
                            toDatePickerVisibility.value = false
                        }
                    )

                    Ki2OutlinedTextField(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = { toDatePickerVisibility.value = true }),
                        initialValue = state.periodEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        readonly = true,
                        label = { Text(text = stringResource(R.string.wday_date) + " (${stringResource(R.string.invoice_to)})") }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { toDatePickerVisibility.value = true }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar),
                            contentDescription = stringResource(R.string.wday_pick_date),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
package ch.zemog.ki2.gui.screen.wday

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.R
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysHistoryViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import ch.zemog.ki2.gui.widget.Ki2DatePicker
import ch.zemog.ki2.gui.widget.Ki2Popup
import ch.zemog.ki2.gui.widget.TopBar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HistoryView(
    onBackNavClicked: () -> Unit,
    onMenuClicked: () -> Unit,
    onClick: (id: Int) -> Unit
) {
    val vm: WDaysViewModel = viewModel(factory = WDaysViewModelFactory({ WDaysViewModel(
        Graph.wdayRepo) }))
    val uiState = vm.historyUiState

    val datePickerVisibility = remember { mutableStateOf(false) }
    val date = remember { mutableStateOf(LocalDate.now()) }

    // Refresh data when screen becomes visible
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.loadWDaysByDate(uiState.date)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = { TopBar(
            title = stringResource(Screen.WDaysHistory.titleResId),
            onMenuClicked = onMenuClicked,
            onBackNavClicked = onBackNavClicked
        ) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Ki2DatePicker(
                visible = datePickerVisibility.value,
                onVisibleChange = { datePickerVisibility.value = it },
                date = date.value,
                onDateChange = { date.value = it },
                onConfirm = {
                    vm.loadWDaysByDate(date.value)
                }
            )

            // Date display banner at the top
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 16.dp)
                    .clickable { datePickerVisibility.value = true },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = date.value.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    IconButton(onClick = { datePickerVisibility.value = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar),
                            contentDescription = "Change date",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            when {
                uiState.loading -> Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(text = stringResource(ch.zemog.ki2.R.string.loading))
                }

                uiState.error != null -> Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "ERROR: ${uiState.error}")
                }

                else -> {
                    // Group wdays by date, then by kid
                    val groupedWDays = uiState.wDays
                        .groupBy { it.date }
                        .toSortedMap()
                        .mapValues { (_, wdays) ->
                            // Group WDays by kid within each date
                            wdays.groupBy { it.kid.id }
                                .values
                                .sortedBy { it.first().kid.name }
                        }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        groupedWDays.forEach { (date, kidGroups) ->
                            // WDays grouped by kid for this date
                            items(
                                items = kidGroups,
                                key = { wdayGroup -> "kid_${wdayGroup.first().kid.id}_$date" }
                            ) { wdayGroup ->
                                GroupedHistoryWDayItem(
                                    wdays = wdayGroup,
                                    onClick = onClick,
                                    vm = vm
                                )
                            }

                            // Spacer between date groups
                            item(key = "spacer_$date") {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun GroupedHistoryWDayItem(
    wdays: List<WDay>,
    onClick: (Int) -> Unit,
    vm: WDaysViewModel
) {
    // If there's only one WDay, show the old single-item UI
    if (wdays.size == 1) {
        SwipeableDismissWDayItem(
            wday = wdays.first(),
            onClick = onClick,
            vm = vm
        )
    } else {
        // Multiple WDays for the same kid - show grouped card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp, start = 16.dp, end = 16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Kid name header
                Text(
                    text = wdays.first().kid.name,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    style = androidx.compose.material.MaterialTheme.typography.h6,
                    fontWeight = FontWeight.SemiBold
                )

                // Time slots
                wdays.sortedBy { it.arrival }.forEachIndexed { index, wday ->
                    TimeSlotRow(
                        wday = wday,
                        onClick = onClick,
                        vm = vm,
                        showDivider = index < wdays.size - 1
                    )
                }
            }
        }
    }
}
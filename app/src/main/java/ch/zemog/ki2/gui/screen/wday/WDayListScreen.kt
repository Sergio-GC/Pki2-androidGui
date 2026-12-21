package ch.zemog.ki2.gui.screen.wday

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.MaterialTheme
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme as MaterialTheme3
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.toLowerCase
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import ch.zemog.ki2.gui.widget.Ki2Popup
import ch.zemog.ki2.gui.widget.TopBar
import java.time.format.DateTimeFormatter
import ch.zemog.ki2.R

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun WDayListScreen(
    onClick: (Int) -> Unit = {},
    onMenuClicked: () -> Unit = {}
) {
    val vm: WDaysViewModel = viewModel(factory = WDaysViewModelFactory{ WDaysViewModel(Graph.wdayRepo) } )
    val state = vm.uiState

    // Refresh data when screen becomes visible
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = { TopBar(
            title = stringResource(Screen.Home.titleResId),
            onMenuClicked = onMenuClicked
        ) },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                backgroundColor = MaterialTheme3.colorScheme.primary,
                onClick = { onClick(0) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    tint = Color.White
                )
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
                CircularProgressIndicator(color = MaterialTheme3.colorScheme.primary)
                Text(text = stringResource(ch.zemog.ki2.R.string.loading))
            }

            state.error != null -> Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "ERROR: ${state.error}")
            }

            else -> {
                // Group wdays by date, then by kid
                val groupedWDays = state.wDays
                    .groupBy { it.date }
                    .toSortedMap()
                    .mapValues { (_, wdays) ->
                        // Group WDays by kid within each date
                        wdays.groupBy { it.kid.id }
                            .values
                            .sortedBy { it.first().kid.name }
                    }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    groupedWDays.forEach { (date, kidGroups) ->
                        // Date header
                        item(key = "header_$date") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                color = MaterialTheme3.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")).capitalize(locale = Locale.current),
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.h6,
                                    color = MaterialTheme.colors.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // WDays grouped by kid for this date
                        items(
                            items = kidGroups,
                            key = { wdayGroup -> "kid_${wdayGroup.first().kid.id}_$date" }
                        ) { wdayGroup ->
                            GroupedWDayItem(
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

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun GroupedWDayItem(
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme3.colorScheme.surface)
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
                    style = MaterialTheme.typography.h6,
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

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TimeSlotRow(
    wday: WDay,
    onClick: (Int) -> Unit,
    vm: WDaysViewModel,
    showDivider: Boolean
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    // State for popup confirmation
    val showArrivalPopup = remember { mutableStateOf(false) }
    val showDeparturePopup = remember { mutableStateOf(false) }
    val showDeletePopup = remember { mutableStateOf(false) }

    // Confirmation popups
    Ki2Popup(
        visible = showArrivalPopup.value,
        title = String.format(stringResource(R.string.wdayTimeUpdateRequest), stringResource(R.string.wday_arrival).toLowerCase(Locale.current)),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.updateTime(wday, true)
        },
        onDismiss = {
            showArrivalPopup.value = false
        }
    )

    Ki2Popup(
        visible = showDeparturePopup.value,
        title = String.format(stringResource(R.string.wdayTimeUpdateRequest), stringResource(R.string.wday_departure).toLowerCase(Locale.current)),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.updateTime(wday, false)
        },
        onDismiss = {
            showDeparturePopup.value = false
        }
    )

    Ki2Popup(
        visible = showDeletePopup.value,
        title = stringResource(R.string.action_confirm),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.deleteWDay(wday.id)
        },
        onDismiss = {
            showDeletePopup.value = false
        }
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Arrival time
            Pill(
                modifier = Modifier.widthIn(min = 75.dp),
                text = wday.arrival?.format(timeFormatter),
                onLongClick = { showArrivalPopup.value = true },
                onClick = { onClick(wday.id) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Arrow or dash
            Text(
                text = "→",
                style = MaterialTheme.typography.body1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Departure time
            Pill(
                modifier = Modifier.widthIn(min = 75.dp),
                text = wday.departure?.format(timeFormatter),
                onLongClick = { showDeparturePopup.value = true },
                onClick = { onClick(wday.id) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Delete button
            IconButton(
                onClick = { showDeletePopup.value = true }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_trash),
                    contentDescription = "Delete",
                    tint = MaterialTheme3.colorScheme.error
                )
            }
        }

        if (showDivider) {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SwipeableDismissWDayItem(
    wday: WDay,
    onClick: (Int) -> Unit,
    vm: WDaysViewModel
) {
    val showDeletePopup = remember { mutableStateOf(false) }
    val dismissState = rememberDismissState(
        confirmStateChange = {
            if(it == DismissValue.DismissedToEnd || it == DismissValue.DismissedToStart){
                showDeletePopup.value = true
                // Don't settle in the dismissed state: the row snaps back and
                // the popup decides. Confirm deletes it (the list refreshes),
                // Cancel leaves it where it was.
                false
            } else {
                true
            }
        }
    )

    Ki2Popup(
        visible = showDeletePopup.value,
        title = stringResource(R.string.action_confirm),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.deleteWDay(wday.id)
        },
        onDismiss = {
            showDeletePopup.value = false
        }
    )

    SwipeToDismiss(
        state = dismissState,
        background = {
            val isDragging = dismissState.progress.fraction > 0.75f &&
                    dismissState.dismissDirection != null

            val color by animateColorAsState(
                if(isDragging) Color.Red else Color.Transparent,
                label = ""
            )

            Box(
                modifier = Modifier.fillMaxSize()
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ){
                Icon(
                    painter = painterResource(R.drawable.ic_trash),
                    contentDescription = null,
                    tint = Color.White
                )
            }
        },
        directions = setOf(DismissDirection.EndToStart, DismissDirection.StartToEnd),
        dismissThresholds = { FractionalThreshold(0.75f) },
        dismissContent = {
            WDayItem(
                wday= wday,
                onClick = { onClick(wday.id) },
                vm = vm
            )
        }
    )
}

@Composable
fun WDayItem(
    wday: WDay,
    onClick: (Int) -> Unit,
    vm: WDaysViewModel
){
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    // State for popup confirmation
    val showArrivalPopup = remember { mutableStateOf(false) }
    val showDeparturePopup = remember { mutableStateOf(false) }

    // Confirmation popups
    Ki2Popup(
        visible = showArrivalPopup.value,
        title = String.format(stringResource(R.string.wdayTimeUpdateRequest), stringResource(R.string.wday_arrival).toLowerCase(Locale.current)),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.updateTime(wday, true)
        },
        onDismiss = {
            showArrivalPopup.value = false
        }
    )

    Ki2Popup(
        visible = showDeparturePopup.value,
        title = String.format(stringResource(R.string.wdayTimeUpdateRequest), stringResource(R.string.wday_departure).toLowerCase(Locale.current)),
        message = stringResource(R.string.irreversibleAction),
        onConfirm = {
            vm.updateTime(wday, false)
        },
        onDismiss = {
            showDeparturePopup.value = false
        }
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, start = 16.dp, end = 16.dp)
            .clickable{
                onClick(wday.id)
            },
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme3.colorScheme.surface)
    ){
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            // Left corner = arrival hour
            Pill(
                modifier = Modifier.widthIn(min = 90.dp),
                text = wday.arrival?.format(timeFormatter),
                onLongClick = { showArrivalPopup.value = true },
                onClick = { onClick(wday.id) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Middle = Kid name
            Pill(
                modifier = Modifier.weight(1f),
                onClick = { onClick(wday.id) },
                content = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = wday.kid.name,
                            style = MaterialTheme.typography.h6,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Right corner = departure hour

            Pill(
                modifier = Modifier.widthIn(min = 90.dp),
                text = wday.departure?.format(timeFormatter),
                onLongClick = { showDeparturePopup.value = true },
                onClick = { onClick(wday.id) }
            )
        }
    }
}


@Composable
fun Pill(
    modifier: Modifier = Modifier,
    text: String? = "",
    content: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
){
    val shape = RoundedCornerShape(999.dp)

    Surface(
        modifier = modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = shape,
        color = MaterialTheme3.colorScheme.surface
    ) {
        if(content != null){
            content()
        } else {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text ?: "--",
                    style = MaterialTheme.typography.h6,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
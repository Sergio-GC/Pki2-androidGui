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
import androidx.compose.material3.MaterialTheme as MaterialTheme3
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.data.models.WDay
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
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
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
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
                // Group wdays by date
                val groupedWDays = state.wDays.groupBy { it.date }
                    .toSortedMap()

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    groupedWDays.forEach { (date, wdays) ->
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

                        // WDays for this date
                        items(
                            items = wdays,
                            key = { wday -> wday.id }
                        ) { wday ->
                            SwipeableDismissWDayItem(
                                wday = wday,
                                onClick = { onClick(wday.id) },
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
fun SwipeableDismissWDayItem(
    wday: WDay,
    onClick: (Int) -> Unit,
    vm: WDaysViewModel
) {
    val dismissState = rememberDismissState(
        confirmStateChange = {
            if(it == DismissValue.DismissedToEnd || it == DismissValue.DismissedToStart){
                vm.deleteWDay(wday.id)
            }
            true
        }
    )

    SwipeToDismiss(
        state = dismissState,
        background = {
            val isDragging = dismissState.progress.fraction > 0.1f &&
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
        dismissThresholds = { FractionalThreshold(0.25f) },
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
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyy")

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
                modifier = Modifier.weight(1f),
                text = wday.arrival?.format(timeFormatter),
                onLongClick = { vm.updateTime(wday, true) },
                onClick = { onClick(wday.id) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Middle = Kid name
            Pill(
                modifier = Modifier.weight(2f),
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
                            style = MaterialTheme.typography.h5,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Right corner = departure hour

            Pill(
                modifier = Modifier.weight(1f),
                text = wday.departure?.format(timeFormatter),
                onLongClick = { vm.updateTime(wday, false) },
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
            Text(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                text = text ?: "--",
                style = MaterialTheme.typography.h6,
                maxLines = 1
            )
        }
    }
}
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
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

    Scaffold(
        topBar = { TopBar(
            title = Screen.Home.title,
            onMenuClicked = onMenuClicked
        ) },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                backgroundColor = colorResource(R.color.app_bar_color),
                onClick = { onClick(0) }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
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
                Text(text = "Loading...")
            }

            state.error != null -> Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "ERROR: ${state.error}")
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(state.wDays){ wday ->
                    // Swipe state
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
                                    imageVector = Icons.Default.Delete,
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
            }
        }
    }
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
            .padding(bottom = 8.dp, start = 8.dp, end = 8.dp)
            .clickable{
                onClick
            },
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors().copy(containerColor = Color(0xFFF4F4F5))
    ){
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            // Left corner = arrival hour
            Pill(
                text = wday.arrival?.format(timeFormatter),
                onLongClick = { vm.updateTime(wday, true) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Middle = Date and kid name
            Pill(
                modifier = Modifier.weight(1f),
                onClick = { onClick(wday.id) },
                content = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = wday.date.format(dateFormatter),
                            style = MaterialTheme.typography.h5,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = wday.kid.name,
                            style = MaterialTheme.typography.h5,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Right corner = departure hour

            Pill(
                text = wday.departure?.format(timeFormatter),
                onLongClick = { vm.updateTime(wday, false) }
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
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = shape,
        color = Color(0xFFF4F4F5)
    ) {
        if(content != null){
            content()
        } else {
            Text(
                text = text ?: "--",
                style = MaterialTheme.typography.h6
            )
        }
    }
}
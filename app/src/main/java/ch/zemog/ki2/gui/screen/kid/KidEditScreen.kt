package ch.zemog.ki2.gui.screen.kid

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.zemog.ki2.R
import ch.zemog.ki2.data.models.Kid
import ch.zemog.ki2.di.Graph
import ch.zemog.ki2.gui.screen.Screen
import ch.zemog.ki2.gui.screen.wday.TimeSlotRow
import ch.zemog.ki2.gui.ui_state.kids.KidsEditUIState
import ch.zemog.ki2.gui.viewmodel.kids.KidsEditViewModel
import ch.zemog.ki2.gui.viewmodel.wdays.WDaysViewModelFactory
import ch.zemog.ki2.gui.widget.Ki2DatePicker
import ch.zemog.ki2.gui.widget.Ki2DropdownSelector
import ch.zemog.ki2.gui.widget.Ki2IconButton
import ch.zemog.ki2.gui.widget.Ki2OutlinedTextField
import ch.zemog.ki2.gui.widget.TopBar
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun KidEditScreen(
    id: Int,
    onBackNavClicked: () -> Unit = {},
    onMenuClicked: () -> Unit = {},
){
    val viewModel: KidsEditViewModel = viewModel(factory = WDaysViewModelFactory { KidsEditViewModel(Graph.kidsRepo) })
    val state = viewModel.uiState

    // On page load
    LaunchedEffect(id) {
        viewModel.load(id)
    }

    val screenName = stringResource(Screen.EditKid.titleResId)
    val title = if(id == 0) {
        stringResource(R.string.screen_create, screenName)
    } else {
        stringResource(R.string.screen_edit, screenName)
    }

    Scaffold(
        topBar = {
            TopBar(
                title = title,
                onMenuClicked = onMenuClicked,
                onBackNavClicked = onBackNavClicked
            )
        },
        floatingActionButton = {
            if (!state.loading && (state.error == null || state.error == "")) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = 15.dp, end = 15.dp),
                    onClick = {
                        viewModel.save(onSuccess = {
                            onBackNavClicked()
                        })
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
            state.loading -> {
                Column(
                    modifier = Modifier.padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null -> {
                Column(
                    modifier = Modifier.padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(text = state.error)
                }
            }

            state.kid != null -> {
                Column(modifier = Modifier.padding(innerPadding)) {
                    KidEditForm(
                        state = state,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun KidEditForm(
    state: KidsEditUIState,
    viewModel: KidsEditViewModel
){
    val datePickerVisibility = remember { mutableStateOf(false) }
    val birthdate = remember { mutableStateOf(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toLocalDate() )}

    LaunchedEffect(state.kid?.id) {
        viewModel.loadPossibleSiblings()
        state.kid?.birthDate?.let { birthdate.value = it }
        viewModel.updateName(state.kid?.name ?: "")
        viewModel.updateLastname(state.kid?.lastName ?: "")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Row 1: First and last name text fields
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Ki2OutlinedTextField(
                modifier = Modifier.weight(1f),
                initialValue = state.name,
                onValueChange = { viewModel.updateName(it) },
                placeholder = { Text(text = stringResource(R.string.kid_first_name)) },
                label = { Text(text = stringResource(R.string.kid_first_name)) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Ki2OutlinedTextField(
                modifier = Modifier.weight(1f),
                initialValue = state.lastName ?: "",
                onValueChange = { viewModel.updateLastname(it) },
                placeholder = { Text(text = stringResource(R.string.kid_last_name)) },
                label = { Text(text = stringResource(R.string.kid_last_name)) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row 2: Birth date picker
        Row {
            Ki2DatePicker(
                visible = datePickerVisibility.value,
                onVisibleChange = { datePickerVisibility.value = it },
                date = birthdate.value,
                onDateChange = { birthdate.value = it },
                onConfirm = {
                    viewModel.updateBirthDate(birthdate.value as LocalDate)
                }
            )
            Ki2OutlinedTextField(
                modifier = Modifier
                    .width(300.dp)
                    .clickable(onClick = { datePickerVisibility.value = true }),
                initialValue = birthdate.value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")).toString(),
                readonly = true,
                label = { Text(text = stringResource(R.string.kid_birthdate)) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { datePickerVisibility.value = true }
            ) {
                Icon(
                    imageVector = Icons.Rounded.DateRange,
                    contentDescription = stringResource(R.string.wday_pick_date)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row 3: List of siblings
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = stringResource(R.string.kid_siblings), style = TextStyle(fontSize = 20.sp))

            Spacer(modifier = Modifier.width(16.dp))

            Ki2IconButton(
                buttonColor = colorResource(R.color.app_add_color),
                contentColor = Color.White,
                icon = Icons.Rounded.Add,
                onClick = { viewModel.addNewSiblingEmpty() }
            )
        }

        // Display each sibling relationship
        state.kid?.siblings?.forEachIndexed { index, relationship ->
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Convert available kids to Map<Int, String> for dropdown
                // Include the currently selected kid even if it's not in availableKids
                val kidsMap = state.availableKids.associate {
                    it.id to "${it.name} ${it.lastName ?: ""}"
                }.toMutableMap().apply {
                    // Add the currently selected kid if it exists
                    relationship.toKid?.let { selectedKid ->
                        this[selectedKid.id] = "${selectedKid.name} ${selectedKid.lastName ?: ""}"
                    }
                }

                Ki2DropdownSelector(
                    defaultLabel = stringResource(R.string.kid_select_sibling),
                    values = kidsMap,
                    selectedId = relationship.toKidId.takeIf { it != -1 },
                    onSelected = { selectedKidId ->
                        viewModel.updateSiblingRelationship(index, selectedKidId)
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Ki2IconButton(
                    buttonColor = colorResource(R.color.app_rem_color),
                    contentColor = Color.White,
                    icon = Icons.Rounded.Delete,
                    onClick = { viewModel.deleteSiblingRelationship(index) }
                )
            }
        }
    }
}
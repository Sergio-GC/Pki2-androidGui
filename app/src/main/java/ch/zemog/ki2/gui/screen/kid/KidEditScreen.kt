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
import androidx.compose.ui.unit.dp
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

    val title = if(id == 0) {"Create ${Screen.EditKid.title}"} else { "Edit ${Screen.EditKid.title}" }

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
                        viewModel.save()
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
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = state.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("First Name") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = state.lastName ?: "",
                onValueChange = { viewModel.updateLastname(it) },
                label = { Text("Last Name") }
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
            OutlinedTextField(
                modifier = Modifier
                    .width(300.dp)
                    .clickable(onClick = { datePickerVisibility.value = true }),
                value = birthdate.value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")).toString(),
                onValueChange = { },
                readOnly = true,
                label = { Text(text = "Birthdate") }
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

        Spacer(modifier = Modifier.height(16.dp))

        // Row 3: List of siblings
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "Siblings")
            IconButton(
                onClick = {
                    viewModel.addNewSiblingEmpty()
                },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add a new sibling"
                )
            }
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
                    defaultLabel = "Select a sibling",
                    values = kidsMap,
                    selectedId = relationship.toKidId.takeIf { it != -1 },
                    onSelected = { selectedKidId ->
                        viewModel.updateSiblingRelationship(index, selectedKidId)
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        viewModel.deleteSiblingRelationship(index)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete sibling relationship"
                    )
                }
            }
        }
    }
}
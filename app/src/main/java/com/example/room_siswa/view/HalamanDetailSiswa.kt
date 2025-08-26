// [1] Current file path: G:/S5/Room_Siswa/app/src/main/java/com/example/room_siswa/view/HalamanDetailSiswa.kt.
// File contents:
// Part 2

package com.example.room_siswa.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
// import androidx.compose.runtime.ComposableOpenTarget // This import is often not needed directly
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.room_siswa.R
import com.example.room_siswa.room.Siswa
import com.example.room_siswa.uicontroller.DestinasiNavigasi
import com.example.room_siswa.uicontroller.SiswaTopAppBar
// import com.example.room_siswa.viewmodel.DetailSiswa // This might be an unused import if DetailSiswaUiState contains DetailSiswa
import com.example.room_siswa.viewmodel.DetailSiswaUiState
import com.example.room_siswa.viewmodel.DetailViewModel
import com.example.room_siswa.viewmodel.PenyediaViewModel
import com.example.room_siswa.viewmodel.toSiswa
import kotlinx.coroutines.launch

object DestinasiDetailSiswa : DestinasiNavigasi {
    override val route = "detail_siswa"
    override val titleRes = R.string.detail_siswa
    const val itemIdArg = "idSiswa" // This is correct for navigation argument key
    val routeWithArgs = "$route/{$itemIdArg}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (Int) -> Unit, // Changed: Expects an Int (the item ID)
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Collect uiState ONCE at a higher level if used in multiple places (like FAB and Body)
    val uiState by viewModel.uiDetailState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier, // Apply the main modifier to the Scaffold
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetailSiswa.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Make sure detailSiswa in uiState is not null before accessing id
                    // Or if your DetailSiswa data class has a default id (e.g. 0 or -1)
                    // that navigateToEditItem can handle, that's also an option.
                    val itemId = uiState.detailSiswa.id
                    // You might want to check if itemId is valid before navigating
                    // e.g., if (itemId != 0 && itemId != -1) // depending on your default/invalid id
                    navigateToEditItem(itemId)
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)) // Modifier for the FAB itself
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_siswa)
                )
            }
        } // Removed the trailing modifier = modifier here, it was redundant
    ) { innerPadding ->
        // No need to collect uiState again here, it's already collected above
        BodyDetailDataSiswa(
            detailSiswaUiState = uiState, // Pass the already collected uiState
            onDelete = {
                coroutineScope.launch {
                    viewModel.deleteSiswa()
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding) // Apply padding from Scaffold
                .verticalScroll(rememberScrollState())
                .padding(bottom = dimensionResource(id = R.dimen.padding_medium)) // Optional: Add extra padding if FAB overlaps content
        )
    }
}

@Composable
private fun BodyDetailDataSiswa(
    detailSiswaUiState: DetailSiswaUiState,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier // This modifier is passed from the Scaffold's content lambda
) {
    Column(
        // The modifier passed in should include padding from Scaffold (innerPadding)
        // and any other modifiers like verticalScroll.
        // The padding here is additional padding for the content *within* the scrollable area.
        modifier = modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
    ) {
        var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

        DetailDataSiswa(
            siswa = detailSiswaUiState.detailSiswa.toSiswa(), // Assuming detailSiswa is never null here
            // Or handle potential nullability if detailSiswa can be null
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(
            onClick = { deleteConfirmationRequired = true },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.delete))
        }

        if (deleteConfirmationRequired) {
            DeleteConfirmationDialog(
                onDeleteConfirm = {
                    deleteConfirmationRequired = false
                    onDelete()
                },
                onDeleteCancel = { deleteConfirmationRequired = false },
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)) // This padding is for the dialog itself
            )
        }
    }
}

@Composable
fun DetailDataSiswa(
    siswa: Siswa, // Assuming Siswa is the type after toSiswa()
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            BarisDetailData(
                labelResID = R.string.nama1,
                itemDetail = siswa.nama,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(id = R.dimen.padding_medium)
                )
            )
            BarisDetailData(
                labelResID = R.string.alamat1,
                itemDetail = siswa.alamat,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(id = R.dimen.padding_medium)
                )
            )
            BarisDetailData(
                labelResID = R.string.telepon1,
                itemDetail = siswa.telepon,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(id = R.dimen.padding_medium)
                )
            )
        }
    }
}

@Composable
private fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(text = stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { /* onDeleteCancel() or nothing if explicit buttons are required */ },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.tanya)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(text = stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(text = stringResource(R.string.yes))
            }
        }
    )
}

package com.example.ucp2pam.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.R
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.uicontroller.route.DestinasiDetail
import com.example.ucp2pam.viewmodel.DetailViewModel
import com.example.ucp2pam.viewmodel.PenyediaViewModel
import com.example.ucp2pam.viewmodel.StatusUiDetail
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusDetail = viewModel.statusUiDetail
    val coroutineScope = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.getDetailHewan()
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (statusDetail is StatusUiDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(statusDetail.hewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_hewan)
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        when (statusDetail) {
            is StatusUiDetail.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is StatusUiDetail.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusDetail.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is StatusUiDetail.Success -> {
                DetailHewanBody(
                    hewan = statusDetail.hewan,
                    onDelete = {
                        coroutineScope.launch {
                            if (viewModel.deleteHewan()) {
                                navigateBack()
                            }
                        }
                    },
                    modifier = Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                )
            }
        }
    }
}

@Composable
private fun DetailHewanBody(
    hewan: DataHewan,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }
    val rupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(hewan.harga)

    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_large)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                BarisDetailData(
                    label = stringResource(R.string.label_id_hewan),
                    nilai = "#${hewan.id}"
                )
                BarisDetailData(
                    label = stringResource(R.string.label_nama_hewan),
                    nilai = hewan.nama
                )
                BarisDetailData(
                    label = stringResource(R.string.label_jenis),
                    nilai = hewan.jenis
                )
                BarisDetailData(
                    label = stringResource(R.string.label_tanggal_lahir),
                    nilai = if (hewan.tanggalLahir.isNullOrBlank()) {
                        stringResource(R.string.strip_kosong)
                    } else {
                        hewan.tanggalLahir
                    }
                )
                BarisDetailData(
                    label = stringResource(R.string.label_harga),
                    nilai = rupiah
                )
                BarisDetailData(
                    label = stringResource(R.string.label_status),
                    nilai = stringResource(
                        if (hewan.status == "tersedia") R.string.tersedia else R.string.terjual
                    )
                )
            }
        }

        OutlinedButton(
            onClick = { deleteConfirmationRequired = true },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.hapus_data_ternak))
        }

        if (deleteConfirmationRequired) {
            AlertDialog(
                onDismissRequest = { deleteConfirmationRequired = false },
                title = { Text(stringResource(R.string.attention)) },
                text = { Text(stringResource(R.string.tanya)) },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmationRequired = false }) {
                        Text(stringResource(R.string.no))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        deleteConfirmationRequired = false
                        onDelete()
                    }) {
                        Text(stringResource(R.string.yes))
                    }
                }
            )
        }
    }
}

@Composable
private fun BarisDetailData(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = label)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = nilai, fontWeight = FontWeight.Bold)
    }
}
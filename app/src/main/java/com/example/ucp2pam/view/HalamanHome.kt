package com.example.ucp2pam.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.R
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.uicontroller.route.DestinasiHome
import com.example.ucp2pam.viewmodel.HomeViewModel
import com.example.ucp2pam.viewmodel.PenyediaViewModel
import com.example.ucp2pam.viewmodel.StatusUiHewan
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val statusUi = viewModel.statusUiHewan

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadHewan()
    }

    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiHewan.Error && statusUi.isUnauthorized) {
            onLogout()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { viewModel.loadHewan() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh)
                        )
                    }
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(
                text = stringResource(R.string.halo_user, viewModel.namaPengguna),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.cari)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

            HomeStatusBody(
                statusUiHewan = statusUi,
                isSearching = viewModel.searchQuery.isNotBlank(),
                onItemClick = navigateToItemDetail,
                onDeleteClick = { viewModel.deleteHewan(it.id) },
                retryAction = viewModel::loadHewan,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun HomeStatusBody(
    statusUiHewan: StatusUiHewan,
    isSearching: Boolean,
    onItemClick: (Int) -> Unit,
    onDeleteClick: (DataHewan) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUiHewan) {
        is StatusUiHewan.Loading -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is StatusUiHewan.Error -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = statusUiHewan.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))
                )
                Button(onClick = retryAction) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
        is StatusUiHewan.Success -> {
            if (statusUiHewan.hewan.isEmpty()) {
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(
                            if (isSearching) R.string.hasil_kosong else R.string.deskripsi_no_item
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = modifier,
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.list_bottom_padding)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    items(items = statusUiHewan.hewan, key = { it.id }) { hewan ->
                        ItemHewanCard(
                            hewan = hewan,
                            onDeleteClick = { onDeleteClick(hewan) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onItemClick(hewan.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemHewanCard(
    hewan: DataHewan,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deleteConfirmationRequired by remember { mutableStateOf(false) }
    val rupiah = remember(hewan.harga) {
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(hewan.harga)
    }

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.format_jenis, hewan.jenis),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!hewan.tanggalLahir.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.format_lahir, hewan.tanggalLahir),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = rupiah,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = stringResource(
                                if (hewan.status == "tersedia") R.string.tersedia else R.string.terjual
                            )
                        )
                    }
                )
                IconButton(onClick = { deleteConfirmationRequired = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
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
                    onDeleteClick()
                }) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }
}
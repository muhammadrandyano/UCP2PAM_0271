package com.example.ternakku.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun TernakApp(viewModel: TernakViewModel) {
    val token by viewModel.savedToken.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(token) {
        if (!token.isNullOrBlank()) {
            viewModel.fetchHewan()
        }
    }

    if (token.isNullOrBlank()) {
        LoginScreen(
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            onLoginClick = { email, password ->
                viewModel.login(email, password)
            }
        )
    } else {
        when (uiState.currentScreen) {
            "MAIN" -> {
                if (uiState.currentTab == 0) {
                    RingkasanScreen(
                        hewanList = uiState.hewanList,
                        username = viewModel.username,
                        onRefresh = { viewModel.fetchHewan() },
                        onNavigateTab = { tab -> viewModel.setTab(tab) },
                        onAddClick = { viewModel.setScreen("ADD") },
                        onItemClick = { hewan -> viewModel.setScreen("DETAIL", hewan) },
                        onLogout = { viewModel.logout() }
                    )
                } else {
                    KatalogScreen(
                        hewanList = uiState.hewanList,
                        onRefresh = { viewModel.fetchHewan() },
                        onNavigateTab = { tab -> viewModel.setTab(tab) },
                        onAddClick = { viewModel.setScreen("ADD") },
                        onItemClick = { hewan -> viewModel.setScreen("DETAIL", hewan) }
                    )
                }
            }
            "ADD" -> {
                TambahEditHewanScreen(
                    hewanToEdit = null,
                    onBack = { viewModel.setScreen("MAIN") },
                    onSave = { nama, jenis, tanggalLahir, harga, status ->
                        viewModel.addHewan(nama, jenis, null, status, harga, tanggalLahir)
                    }
                )
            }
            "DETAIL" -> {
                uiState.selectedHewan?.let { hewan ->
                    DetailHewanScreen(
                        hewan = hewan,
                        onBack = { viewModel.setScreen("MAIN") },
                        onEdit = { viewModel.setScreen("EDIT") },
                        onDelete = { viewModel.deleteHewan(hewan.id) }
                    )
                } ?: run {
                    viewModel.setScreen("MAIN")
                }
            }
            "EDIT" -> {
                uiState.selectedHewan?.let { hewan ->
                    TambahEditHewanScreen(
                        hewanToEdit = hewan,
                        onBack = { viewModel.setScreen("DETAIL") },
                        onSave = { nama, jenis, tanggalLahir, harga, status ->
                            viewModel.updateHewan(hewan.id, nama, jenis, null, status, harga, tanggalLahir)
                        }
                    )
                } ?: run {
                    viewModel.setScreen("MAIN")
                }
            }
        }
    }
}

package com.example.ucp2pam.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.remote.ApiException
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.view.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanViewModel(private val repo: HewanRepository) : ViewModel() {

    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)

    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    /** Hasil create / update / delete. Success berisi pesan dari backend. */
    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Search dilakukan di sisi client (backend tidak punya endpoint search). */
    val listState: StateFlow<UiState<List<Hewan>>> =
        combine(_listState, _query) { state, q ->
            if (state is UiState.Success && q.isNotBlank()) {
                UiState.Success(
                    state.data.filter {
                        it.nama.contains(q, ignoreCase = true) || it.jenis.contains(q, ignoreCase = true)
                    }
                )
            } else state
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Idle)

    fun onQueryChange(q: String) { _query.value = q }

    fun loadAll() {
        viewModelScope.launch {
            _listState.value = UiState.Loading
            repo.getAll()
                .onSuccess { _listState.value = UiState.Success(it.data) }
                .onFailure { _listState.value = it.toError() }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            repo.getById(id)
                .onSuccess { _detailState.value = UiState.Success(it.data) }
                .onFailure { _detailState.value = it.toError() }
        }
    }

    fun create(req: HewanRequest) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            repo.create(req)
                .onSuccess { _actionState.value = UiState.Success(it.message) }
                .onFailure { _actionState.value = it.toError() }
        }
    }

    fun update(id: Int, req: HewanRequest) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            repo.update(id, req)
                .onSuccess { _actionState.value = UiState.Success(it.message) }
                .onFailure { _actionState.value = it.toError() }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            repo.delete(id)
                .onSuccess { _actionState.value = UiState.Success(it.message) }
                .onFailure { _actionState.value = it.toError() }
        }
    }

    fun resetAction() { _actionState.value = UiState.Idle }

    fun clearQuery() { _query.value = "" }

    private fun Throwable.toError() =
        UiState.Error(message ?: "Terjadi kesalahan", (this as? ApiException)?.code ?: 0)
}

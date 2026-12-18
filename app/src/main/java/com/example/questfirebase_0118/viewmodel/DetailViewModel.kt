package com.example.questfirebase_0118.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.questfirebase_0118.modeldata.Siswa
import com.example.questfirebase_0118.repositori.RepositorySiswa
import com.example.questfirebase_0118.view.route.DestinasiDetail
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiDetail {
    data class Success(val satuSiswa: Siswa) : StatusUiDetail
    object Error : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa.toLong())
                if (siswa != null) {
                    StatusUiDetail.Success(satuSiswa = siswa)
                } else {
                    StatusUiDetail.Error
                }
            } catch (e: IOException) {
                StatusUiDetail.Error
            } catch (e: Exception) {
                StatusUiDetail.Error
            }
        }
    }

    suspend fun hapusSatuSiswa() {
        repositorySiswa.hapusSatuSiswa(idSiswa.toLong())
    }
}

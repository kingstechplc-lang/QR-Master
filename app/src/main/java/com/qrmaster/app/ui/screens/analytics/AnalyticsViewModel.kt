package com.qrmaster.app.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrmaster.app.data.database.TypeCount
import com.qrmaster.app.data.repository.QRHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    repository: QRHistoryRepository
) : ViewModel() {

    val totalGenerated = repository.getCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalFavorites = repository.getFavoriteCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val weeklyCount = repository.getCountSince(
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val typeDistribution = repository.getTypeDistribution()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

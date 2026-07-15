package com.qrmaster.app.ui.screens.batch

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrmaster.app.data.model.QRGenerateConfig
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.data.model.QRType
import com.qrmaster.app.data.repository.QRHistoryRepository
import com.qrmaster.app.util.QRCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class BatchGenerateViewModel @Inject constructor(
    private val repository: QRHistoryRepository
) : ViewModel() {

    var items = mutableStateListOf<String>()
        private set

    var generatedBitmaps = mutableStateListOf<Bitmap>()
        private set

    var isGenerating by mutableStateOf(false)
        private set

    var progress by mutableStateOf(0f)
        private set

    fun addItem(content: String) {
        items.add(content)
    }

    fun removeItem(index: Int) {
        if (index in items.indices) items.removeAt(index)
    }

    fun generateAll(context: Context) {
        if (items.isEmpty()) return

        viewModelScope.launch {
            isGenerating = true
            progress = 0f
            generatedBitmaps.clear()

            items.forEachIndexed { index, content ->
                val bitmap = withContext(Dispatchers.Default) {
                    val type = QRCodeGenerator.detectQRType(content)
                    val config = QRGenerateConfig(
                        content = content,
                        type = type,
                        foregroundColor = 0xFF000000,
                        backgroundColor = 0xFFFFFFFF
                    )
                    QRCodeGenerator.generateGradientBitmap(config)
                }

                generatedBitmaps.add(bitmap)
                progress = (index + 1).toFloat() / items.size

                repository.insert(
                    QRHistoryItem(content = content, type = QRCodeGenerator.detectQRType(content))
                )
            }

            isGenerating = false
            progress = 1f
        }
    }
}

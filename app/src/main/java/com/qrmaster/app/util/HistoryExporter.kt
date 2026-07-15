package com.qrmaster.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.qrmaster.app.data.model.QRHistoryItem
import com.qrmaster.app.data.model.QRType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object HistoryExporter {

    fun exportAsJson(items: List<QRHistoryItem>): String {
        val jsonArray = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("content", item.content)
                put("type", item.type.name)
                put("timestamp", item.timestamp)
                put("date", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(item.timestamp)))
                put("isFavorite", item.isFavorite)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString(2)
    }

    fun exportAsCsv(items: List<QRHistoryItem>): String {
        val sb = StringBuilder()
        sb.appendLine("Content,Type,Timestamp,Date,Favorite")
        items.forEach { item ->
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(item.timestamp))
            sb.appendLine("\"${item.content.replace("\"", "\"\"")}\",${item.type.name},${item.timestamp},\"$date\",${item.isFavorite}")
        }
        return sb.toString()
    }

    fun exportAsText(items: List<QRHistoryItem>): String {
        val sb = StringBuilder()
        sb.appendLine("=== QR Master History Export ===")
        sb.appendLine("Exported: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
        sb.appendLine("Total items: ${items.size}")
        sb.appendLine("================================")
        sb.appendLine()

        items.forEachIndexed { index, item ->
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(item.timestamp))
            sb.appendLine("#${index + 1} [${QRTypeHelper.getDisplayName(item.type)}]")
            sb.appendLine("Date: $date")
            sb.appendLine("Content: ${item.content}")
            if (item.isFavorite) sb.appendLine("★ Favorite")
            sb.appendLine()
        }
        return sb.toString()
    }

    fun saveToFile(context: Context, content: String, filename: String, mimeType: String): File {
        val file = File(context.cacheDir, filename)
        FileWriter(file).use { writer ->
            writer.write(content)
        }
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Export History"))
    }
}

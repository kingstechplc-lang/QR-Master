package com.qrmaster.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.qrmaster.app.data.model.QRType

object ScanActions {

    fun getActions(type: QRType, content: String): List<ScanAction> {
        return when (type) {
            QRType.URL -> listOf(
                ScanAction("Open Link", Icons.Filled.OpenInBrowser) { openUrl(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.PHONE -> listOf(
                ScanAction("Call", Icons.Filled.Phone) { openDialer(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.EMAIL -> listOf(
                ScanAction("Email", Icons.Filled.Email) { openEmail(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.WIFI -> listOf(
                ScanAction("Connect", Icons.Filled.Wifi) { /* WiFi connect intent */ copyToClipboard(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.CONTACT -> listOf(
                ScanAction("Add Contact", Icons.Filled.PersonAdd) { openContactIntent(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.SMS -> listOf(
                ScanAction("SMS", Icons.Filled.Message) { openSms(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.LOCATION -> listOf(
                ScanAction("Maps", Icons.Filled.Map) { openMaps(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.EVENT -> listOf(
                ScanAction("Calendar", Icons.Filled.CalendarMonth) { addCalendarEvent(it, content) },
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
            QRType.TEXT -> listOf(
                ScanAction("Copy", Icons.Filled.ContentCopy) { copyToClipboard(it, content) },
                ScanAction("Share", Icons.Filled.Share) { shareText(it, content) }
            )
        }
    }

    private fun openUrl(context: Context, url: String) {
        try {
            val uri = Uri.parse(url)
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open URL", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDialer(context: Context, phone: String) {
        val tel = phone.removePrefix("tel:")
        val uri = Uri.parse("tel:$tel")
        context.startActivity(Intent(Intent.ACTION_DIAL, uri))
    }

    private fun openEmail(context: Context, content: String) {
        try {
            val mailto = Uri.parse(content)
            context.startActivity(Intent(Intent.ACTION_SENDTO, mailto))
        } catch (e: Exception) {
            val email = content.removePrefix("mailto:").substringBefore("?")
            val uri = Uri.parse("mailto:$email")
            context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
        }
    }

    private fun openSms(context: Context, content: String) {
        val smsBody = content.removePrefix("sms:").removePrefix("smsto:").substringAfter("?body=")
        val phone = content.removePrefix("sms:").removePrefix("smsto:").substringBefore("?")
        val uri = Uri.parse("smsto:$phone")
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", smsBody)
        }
        context.startActivity(intent)
    }

    private fun openMaps(context: Context, content: String) {
        try {
            val geo = Uri.parse(content)
            context.startActivity(Intent(Intent.ACTION_VIEW, geo))
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open maps", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openContactIntent(context: Context, content: String) {
        // Parse vCard and create contact insert intent
        val intent = Intent(Intent.ACTION_INSERT).apply {
            type = "vnd.android.cursor.dir/contact"
            // Basic parsing would go here
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            copyToClipboard(context, content)
        }
    }

    private fun addCalendarEvent(context: Context, content: String) {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            putExtra("title", content.substringAfter("SUMMARY:").substringBefore("\n"))
            type = "vnd.android.cursor.dir/event"
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            copyToClipboard(context, content)
        }
    }

    private fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("QR Content", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share"))
    }
}

data class ScanAction(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val action: (Context) -> Unit
)

// Import for icons
private object Icons {
    object Filled {
        val OpenInBrowser = androidx.compose.material.icons.filled.OpenInBrowser
        val ContentCopy = androidx.compose.material.icons.filled.ContentCopy
        val Share = androidx.compose.material.icons.filled.Share
        val Phone = androidx.compose.material.icons.filled.Phone
        val Email = androidx.compose.material.icons.filled.Email
        val Wifi = androidx.compose.material.icons.filled.Wifi
        val PersonAdd = androidx.compose.material.icons.filled.PersonAdd
        val Message = androidx.compose.material.icons.filled.Message
        val Map = androidx.compose.material.icons.filled.Map
        val CalendarMonth = androidx.compose.material.icons.filled.CalendarMonth
    }
}

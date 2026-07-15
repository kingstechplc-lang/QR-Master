package com.qrmaster.app.util

import com.qrmaster.app.data.model.QRType

object QRTypeHelper {

    fun getDisplayName(type: QRType): String = when (type) {
        QRType.TEXT -> "Text"
        QRType.URL -> "URL"
        QRType.WIFI -> "WiFi"
        QRType.CONTACT -> "Contact"
        QRType.EMAIL -> "Email"
        QRType.PHONE -> "Phone"
        QRType.SMS -> "SMS"
        QRType.LOCATION -> "Location"
        QRType.EVENT -> "Event"
    }

    fun getIcon(type: QRType): String = when (type) {
        QRType.TEXT -> "\uD83D\uDCC4"
        QRType.URL -> "\uD83C\uDF10"
        QRType.WIFI -> "\uD83D\uDCF6"
        QRType.CONTACT -> "\uD83D\uDC64"
        QRType.EMAIL -> "\u2709\uFE0F"
        QRType.PHONE -> "\uD83D\uDCDE"
        QRType.SMS -> "\uD83D\uDCE8"
        QRType.LOCATION -> "\uD83D\uDCCD"
        QRType.EVENT -> "\uD83D\uDCC5"
    }

    fun formatContent(type: QRType, parts: Map<String, String>): String {
        return when (type) {
            QRType.TEXT -> parts["text"] ?: ""
            QRType.URL -> {
                val url = parts["url"] ?: ""
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    "https://$url"
                } else url
            }
            QRType.WIFI -> {
                val ssid = parts["ssid"] ?: ""
                val password = parts["password"] ?: ""
                val security = parts["security"] ?: "WPA"
                "WIFI:T:$security;S:$ssid;P:$password;;"
            }
            QRType.CONTACT -> {
                val name = parts["name"] ?: ""
                val phone = parts["phone"] ?: ""
                val email = parts["email"] ?: ""
                "BEGIN:VCARD\nVERSION:3.0\nFN:$name\nTEL:$phone\nEMAIL:$email\nEND:VCARD"
            }
            QRType.EMAIL -> {
                val email = parts["email"] ?: ""
                val subject = parts["subject"] ?: ""
                val body = parts["body"] ?: ""
                "mailto:$email?subject=$subject&body=$body"
            }
            QRType.PHONE -> {
                val phone = parts["phone"] ?: ""
                "tel:$phone"
            }
            QRType.SMS -> {
                val phone = parts["phone"] ?: ""
                val message = parts["message"] ?: ""
                "sms:$phone?body=$message"
            }
            QRType.LOCATION -> {
                val lat = parts["lat"] ?: "0"
                val lng = parts["lng"] ?: "0"
                "geo:$lat,$lng"
            }
            QRType.EVENT -> {
                val title = parts["title"] ?: ""
                val start = parts["start"] ?: ""
                val end = parts["end"] ?: ""
                "BEGIN:VEVENT\nSUMMARY:$title\nDTSTART:$start\nDTEND:$end\nEND:VEVENT"
            }
        }
    }
}

package com.qrmaster.app.data.model

import androidx.compose.ui.graphics.Color

data class QRTemplate(
    val id: String,
    val name: String,
    val icon: String,
    val description: String,
    val type: QRType,
    val defaultParts: Map<String, String>,
    val color: Color
)

object QRTemplates {
    val templates = listOf(
        QRTemplate(
            id = "wifi_home",
            name = "Home WiFi",
            icon = "\uD83C\uDFE0",
            description = "Share your home WiFi network",
            type = QRType.WIFI,
            defaultParts = mapOf("ssid" to "MyHomeWiFi", "password" to "password123", "security" to "WPA"),
            color = Color(0xFF4CAF50)
        ),
        QRTemplate(
            id = "wifi_office",
            name = "Office WiFi",
            icon = "\uD83C\uDFE2",
            description = "Office network access",
            type = QRType.WIFI,
            defaultParts = mapOf("ssid" to "OfficeNetwork", "password" to "", "security" to "WPA"),
            color = Color(0xFF2196F3)
        ),
        QRTemplate(
            id = "wifi_guest",
            name = "Guest WiFi",
            icon = "\uD83C\uDF7F",
            description = "Guest network for visitors",
            type = QRType.WIFI,
            defaultParts = mapOf("ssid" to "Guest-WiFi", "password" to "welcome", "security" to "WPA"),
            color = Color(0xFFFF9800)
        ),
        QRTemplate(
            id = "business_card",
            name = "Business Card",
            icon = "\uD83D\uDCCB",
            description = "Share your contact info",
            type = QRType.CONTACT,
            defaultParts = mapOf("name" to "John Doe", "phone" to "+1234567890", "email" to "john@example.com"),
            color = Color(0xFF9C27B0)
        ),
        QRTemplate(
            id = "website",
            name = "Website URL",
            icon = "\uD83C\uDF10",
            description = "Link to your website",
            type = QRType.URL,
            defaultParts = mapOf("url" to "https://example.com"),
            color = Color(0xFF00BCD4)
        ),
        QRTemplate(
            id = "social_media",
            name = "Social Profile",
            icon = "\uD83D\uDC65",
            description = "Link to social media",
            type = QRType.URL,
            defaultParts = mapOf("url" to "https://twitter.com/username"),
            color = Color(0xFF1DA1F2)
        ),
        QRTemplate(
            id = "email_me",
            name = "Email Me",
            icon = "\u2709\uFE0F",
            description = "Quick email contact",
            type = QRType.EMAIL,
            defaultParts = mapOf("email" to "hello@example.com", "subject" to "Hello!", "body" to ""),
            color = Color(0xFFE91E63)
        ),
        QRTemplate(
            id = "call_me",
            name = "Call Me",
            icon = "\uD83D\uDCDE",
            description = "Quick phone call",
            type = QRType.PHONE,
            defaultParts = mapOf("phone" to "+1234567890"),
            color = Color(0xFF4CAF50)
        ),
        QRTemplate(
            id = "event_conference",
            name = "Conference",
            icon = "\uD83C\uDF93",
            description = "Conference or seminar event",
            type = QRType.EVENT,
            defaultParts = mapOf("title" to "Tech Conference 2025", "start" to "20250315T090000", "end" to "20250315T170000"),
            color = Color(0xFF673AB7)
        ),
        QRTemplate(
            id = "location_office",
            name = "Office Location",
            icon = "\uD83D\uDCCD",
            description = "Share office coordinates",
            type = QRType.LOCATION,
            defaultParts = mapOf("lat" to "37.7749", "lng" to "-122.4194"),
            color = Color(0xFFF44336)
        ),
        QRTemplate(
            id = "sms_feedback",
            name = "SMS Feedback",
            icon = "\uD83D\uDCE8",
            description = "Quick SMS feedback form",
            type = QRType.SMS,
            defaultParts = mapOf("phone" to "+1234567890", "message" to "Feedback: "),
            color = Color(0xFFFF5722)
        ),
        QRTemplate(
            id = "menu",
            name = "Restaurant Menu",
            icon = "\uD83C\uDF7D\uFE0F",
            description = "Link to digital menu",
            type = QRType.URL,
            defaultParts = mapOf("url" to "https://menu.example.com"),
            color = Color(0xFF795548)
        ),
    )
}

package com.example.matterstorage.domain.dto

enum class Ecosystem(val key: String, val displayName: String) {
    APPLE_HOME("apple_home", "Apple Home"),
    GOOGLE_HOME("google_home", "Google Home"),
    ALEXA("alexa", "Alexa"),
    SMARTTHINGS("smartthings", "SmartThings"),
    HOME_ASSISTANT("home_assistant", "HomeAssistant"),
    SONOFF("sonoff", "Sonoff");

    companion object {
        fun fromKey(key: String): Ecosystem? = entries.find { it.key == key }
    }
}
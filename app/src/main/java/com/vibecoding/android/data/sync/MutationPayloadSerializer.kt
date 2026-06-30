package com.vibecoding.android.data.sync

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * Gson configuration that can serialize the domain models used in offline
 * mutation payloads, including Java 8 time types.
 */
object MutationPayloadSerializer {

    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, InstantAdapter)
        .registerTypeAdapter(Duration::class.java, DurationAdapter)
        .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter)
        .create()

    private object InstantAdapter : JsonSerializer<Instant>, JsonDeserializer<Instant> {
        override fun serialize(
            src: Instant,
            typeOfSrc: Type,
            context: JsonSerializationContext
        ): JsonElement = JsonPrimitive(src.toString())

        override fun deserialize(
            json: JsonElement,
            typeOfT: Type,
            context: JsonDeserializationContext
        ): Instant = Instant.parse(json.asString)
    }

    private object DurationAdapter : JsonSerializer<Duration>, JsonDeserializer<Duration> {
        override fun serialize(
            src: Duration,
            typeOfSrc: Type,
            context: JsonSerializationContext
        ): JsonElement = JsonPrimitive(src.toString())

        override fun deserialize(
            json: JsonElement,
            typeOfT: Type,
            context: JsonDeserializationContext
        ): Duration = Duration.parse(json.asString)
    }

    private object LocalDateAdapter : JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        override fun serialize(
            src: LocalDate,
            typeOfSrc: Type,
            context: JsonSerializationContext
        ): JsonElement = JsonPrimitive(src.toString())

        override fun deserialize(
            json: JsonElement,
            typeOfT: Type,
            context: JsonDeserializationContext
        ): LocalDate = LocalDate.parse(json.asString)
    }
}

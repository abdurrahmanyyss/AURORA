package com.aurora.data.local

import android.net.Uri
import androidx.room.TypeConverter
import java.util.Calendar

class AlarmTypeConverters {

    @TypeConverter
    fun fromUri(value: String?): Uri? {
        return value?.let { Uri.parse(it) }
    }

    @TypeConverter
    fun toUri(uri: Uri?): String? {
        return uri?.toString()
    }

    @TypeConverter
    fun fromDaysOfWeek(days: List<Int>?): String? {
        return days?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toDaysOfWeek(value: String?): List<Int> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(",").map { it.toInt() }
    }

    @TypeConverter
    fun fromTags(tags: List<String>?): String? {
        return tags?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toTags(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(",")
    }

    @TypeConverter
    fun fromVibrationPattern(pattern: LongArray?): String? {
        return pattern?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toVibrationPattern(value: String?): LongArray? {
        if (value.isNullOrEmpty()) return null
        return value.split(",").map { it.toLong() }.toLongArray()
    }

    @TypeConverter
    fun fromChallengeConfig(config: ChallengeConfig?): String? {
        return config?.let { it.toJson() }
    }

    @TypeConverter
    fun toChallengeConfig(value: String?): ChallengeConfig? {
        return value?.let { ChallengeConfig.fromJson(it) }
    }
}

data class ChallengeConfig(
    val type: ChallengeType = ChallengeType.NONE,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val questionCount: Int = 3,
    val sequenceLength: Int = 4,
    val shakeCount: Int = 10,
    val stepCount: Int = 50,
    val qrCodeData: String? = null,
    val barcodeData: String? = null,
    val customText: String? = null
) {
    fun toJson(): String {
        return android.util.JsonWriter().let { writer ->
            writer.beginObject()
            writer.name("type").value(type.name)
            writer.name("difficulty").value(difficulty.name)
            writer.name("questionCount").value(questionCount)
            writer.name("sequenceLength").value(sequenceLength)
            writer.name("shakeCount").value(shakeCount)
            writer.name("stepCount").value(stepCount)
            writer.name("qrCodeData").value(qrCodeData)
            writer.name("barcodeData").value(barcodeData)
            writer.name("customText").value(customText)
            writer.endObject()
        }.toString()
    }

    companion object {
        fun fromJson(json: String): ChallengeConfig {
            val reader = android.util.JsonReader(java.io.StringReader(json))
            var type = ChallengeType.NONE
            var difficulty = Difficulty.MEDIUM
            var questionCount = 3
            var sequenceLength = 4
            var shakeCount = 10
            var stepCount = 50
            var qrCodeData: String? = null
            var barcodeData: String? = null
            var customText: String? = null

            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "type" -> type = ChallengeType.valueOf(reader.nextString())
                    "difficulty" -> difficulty = Difficulty.valueOf(reader.nextString())
                    "questionCount" -> questionCount = reader.nextInt()
                    "sequenceLength" -> sequenceLength = reader.nextInt()
                    "shakeCount" -> shakeCount = reader.nextInt()
                    "stepCount" -> stepCount = reader.nextInt()
                    "qrCodeData" -> qrCodeData = reader.nextString()
                    "barcodeData" -> barcodeData = reader.nextString()
                    "customText" -> customText = reader.nextString()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            return ChallengeConfig(
                type = type,
                difficulty = difficulty,
                questionCount = questionCount,
                sequenceLength = sequenceLength,
                shakeCount = shakeCount,
                stepCount = stepCount,
                qrCodeData = qrCodeData,
                barcodeData = barcodeData,
                customText = customText
            )
        }
    }
}

enum class ChallengeType {
    NONE,
    MATH,
    MEMORY,
    TYPING,
    QR_CODE,
    BARCODE,
    SHAKE,
    STEPS
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
    EXTREME
}
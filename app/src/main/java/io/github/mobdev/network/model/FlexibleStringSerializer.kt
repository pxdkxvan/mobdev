package io.github.mobdev.network.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

object FlexibleStringSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleString", PrimitiveKind.STRING)

    override fun serialize(
        encoder: Encoder,
        value: String
    ) {
        encoder.encodeString(value)
    }

    override fun deserialize(decoder: Decoder): String {
        return when (decoder) {
            is JsonDecoder -> {
                val primitive = decoder.decodeJsonElement().jsonPrimitive
                primitive.contentOrNull
                    ?: primitive.longOrNull?.toString()
                    ?: primitive.intOrNull?.toString()
                    ?: primitive.doubleOrNull?.toString()
                    ?: primitive.booleanOrNull?.toString()
                    ?: ""
            }

            else -> decoder.decodeString()
        }
    }
}

package org.owntracks.android.model.messages

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import org.owntracks.android.support.MessageWaypointCollection

object MessageWaypointCollectionSerializer : KSerializer<MessageWaypointCollection> {
  private val listSerializer = ListSerializer(MessageWaypoint.serializer())

  override val descriptor: SerialDescriptor = listSerializer.descriptor

  override fun serialize(encoder: Encoder, value: MessageWaypointCollection) {
    encoder.encodeSerializableValue(listSerializer, value.toList())
  }

  override fun deserialize(decoder: Decoder): MessageWaypointCollection {
    return MessageWaypointCollection().apply {
      addAll(decoder.decodeSerializableValue(listSerializer))
    }
  }
}

package com.blockarms.radio;

import com.blockarms.BlockArms;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: a line for the radio log. An empty sender means a notice from the radio itself. */
public record RadioMessagePayload(String channel, String sender, String message) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RadioMessagePayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("radio_message"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RadioMessagePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, RadioMessagePayload::channel,
			ByteBufCodecs.STRING_UTF8, RadioMessagePayload::sender,
			ByteBufCodecs.STRING_UTF8, RadioMessagePayload::message,
			RadioMessagePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

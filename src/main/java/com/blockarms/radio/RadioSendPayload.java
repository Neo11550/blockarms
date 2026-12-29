package com.blockarms.radio;

import com.blockarms.BlockArms;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something typed into the walkie-talkie. */
public record RadioSendPayload(String message) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RadioSendPayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("radio_send"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RadioSendPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, RadioSendPayload::message, RadioSendPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

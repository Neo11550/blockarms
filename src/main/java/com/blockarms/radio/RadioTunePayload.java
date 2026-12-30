package com.blockarms.radio;

import com.blockarms.BlockArms;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: switch the walkie-talkie to the channel with this code. */
public record RadioTunePayload(String code) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RadioTunePayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("radio_tune"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RadioTunePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, RadioTunePayload::code, RadioTunePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

package com.blockarms.gear;

import com.blockarms.BlockArms;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: a gear key was pressed. */
public record GearActionPayload(int action) implements CustomPacketPayload {
	public static final int TOGGLE_GOGGLES = 0;
	public static final int TAKE_OFF_ATTACHMENTS = 1;

	public static final CustomPacketPayload.Type<GearActionPayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("gear_action"));
	public static final StreamCodec<RegistryFriendlyByteBuf, GearActionPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, GearActionPayload::action, GearActionPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

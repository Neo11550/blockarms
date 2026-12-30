package com.blockarms;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: something happened to a shooter's gun, so it can be animated and heard. */
public record GunEventPayload(int kind, int entity, int value) implements CustomPacketPayload {
	public static final int FIRE = 0;
	/** value = reload time in ticks. */
	public static final int RELOAD = 1;
	public static final int RELOAD_CANCEL = 2;
	/** Your bullet hit something. value = 1 if it killed. */
	public static final int HIT = 3;

	public static final CustomPacketPayload.Type<GunEventPayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("gun_event"));
	public static final StreamCodec<RegistryFriendlyByteBuf, GunEventPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, GunEventPayload::kind,
			ByteBufCodecs.VAR_INT, GunEventPayload::entity,
			ByteBufCodecs.VAR_INT, GunEventPayload::value,
			GunEventPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

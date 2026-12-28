package com.blockarms;

import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: ids of the mobs that are after you, nearest first. */
public record ThreatPayload(List<Integer> ids) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ThreatPayload> TYPE = new CustomPacketPayload.Type<>(BlockArms.id("threats"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ThreatPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ThreatPayload::ids, ThreatPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

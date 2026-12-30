package com.blockarms.radio;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.blockarms.BlockArms;
import com.blockarms.ModSounds;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;

/** Walkie-talkie chat: only people tuned to the same code hear each other. */
public final class Radio {
	public static final String OPEN_CHANNEL = "1";
	public static final int MAX_MESSAGE = 120;
	public static final int MAX_CODE = 12;

	/** The channel code a walkie-talkie is tuned to. */
	public static final DataComponentType<String> CHANNEL = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			BlockArms.id("radio_channel"),
			DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

	private static final Logger LOGGER = LoggerFactory.getLogger("blockarms radio");
	private static final Map<UUID, Long> NEXT_MESSAGE = new HashMap<>();

	/** The walkie-talkie a player would talk on: the one in hand, else the first one carried. */
	public static @Nullable ItemStack walkie(Player player) {
		for (ItemStack held : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
			if (held.getItem() instanceof WalkieTalkieItem) {
				return held;
			}
		}

		Inventory inventory = player.getInventory();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.getItem() instanceof WalkieTalkieItem) {
				return stack;
			}
		}

		return null;
	}

	public static String channel(ItemStack walkie) {
		return walkie.getOrDefault(CHANNEL, OPEN_CHANNEL);
	}

	/** Letters and digits only, upper case. */
	public static String cleanCode(String code) {
		String clean = code.toUpperCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
		return clean.substring(0, Math.min(MAX_CODE, clean.length()));
	}

	/** Drops colour codes and control characters. */
	private static String cleanMessage(String message) {
		StringBuilder out = new StringBuilder();
		message.codePoints()
				.filter(c -> c != '\u00a7' && !Character.isISOControl(c) && Character.getType(c) != Character.FORMAT)
				.limit(MAX_MESSAGE)
				.forEach(out::appendCodePoint);
		return out.toString().strip();
	}

	private static boolean hears(ServerPlayer player, String channel) {
		Inventory inventory = player.getInventory();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.getItem() instanceof WalkieTalkieItem && channel(stack).equals(channel)) {
				return true;
			}
		}

		return false;
	}

	private static void click(ServerPlayer player, SoundEvent sound) {
		((ServerLevel) player.level()).playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.6F, 1.0F);
	}

	private static void send(ServerPlayer player, String raw) {
		ItemStack walkie = walkie(player);
		String message = cleanMessage(raw);
		long now = player.level().getGameTime();

		if (walkie == null || message.isEmpty() || now < NEXT_MESSAGE.getOrDefault(player.getUUID(), 0L)) {
			return;
		}

		NEXT_MESSAGE.put(player.getUUID(), now + 10);
		String channel = channel(walkie);
		String name = player.getName().getString();
		LOGGER.info("[CH {}] {}: {}", channel, name, message);
		click(player, ModSounds.RADIO_OUT);

		for (ServerPlayer other : ((ServerLevel) player.level()).getServer().getPlayerList().getPlayers()) {
			if (hears(other, channel) && ServerPlayNetworking.canSend(other, RadioMessagePayload.TYPE)) {
				ServerPlayNetworking.send(other, new RadioMessagePayload(channel, name, message));

				if (other != player) {
					click(other, ModSounds.RADIO_IN);
				}
			}
		}
	}

	private static void tune(ServerPlayer player, String raw) {
		ItemStack walkie = walkie(player);
		String code = cleanCode(raw);

		if (walkie == null || code.isEmpty()) {
			return;
		}

		walkie.set(CHANNEL, code);
		click(player, ModSounds.RADIO_TUNE);

		List<ServerPlayer> players = ((ServerLevel) player.level()).getServer().getPlayerList().getPlayers();
		long others = players.stream().filter(other -> other != player && hears(other, code)).count();
		ServerPlayNetworking.send(player, new RadioMessagePayload(code, "",
				others == 0 ? "Tuned in. Nobody else is here yet." : "Tuned in. " + others + " other(s) on this channel."));
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(RadioSendPayload.TYPE, RadioSendPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RadioTunePayload.TYPE, RadioTunePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(RadioMessagePayload.TYPE, RadioMessagePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(RadioSendPayload.TYPE, (payload, context) -> send(context.player(), payload.message()));
		ServerPlayNetworking.registerGlobalReceiver(RadioTunePayload.TYPE, (payload, context) -> tune(context.player(), payload.code()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> NEXT_MESSAGE.clear());
	}

	private Radio() {
	}
}

package com.blockarms.explosive;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Right-click to pull the pin and throw. */
public class GrenadeItem extends Item {
	private final Supplier<EntityType<GrenadeEntity>> kind;
	private final String note;

	public GrenadeItem(Properties properties, Supplier<EntityType<GrenadeEntity>> kind, String note) {
		super(properties);
		this.kind = kind;
		this.note = note;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);

		if (level instanceof ServerLevel server) {
			GrenadeEntity grenade = this.kind.get().create(server, EntitySpawnReason.SPAWN_ITEM_USE);

			if (grenade == null) {
				return InteractionResult.FAIL;
			}

			grenade.throwFrom(player);
			server.addFreshEntity(grenade);
			server.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ATTACH, SoundSource.PLAYERS, 0.8F, 1.6F);
			player.getCooldowns().addCooldown(held, 20);

			if (!player.hasInfiniteMaterials()) {
				held.shrink(1);
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable(this.note).withStyle(ChatFormatting.GRAY));
	}
}

package com.blockarms.gear;

import java.util.function.Consumer;

import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Gear that straps onto armour you already wear, or is worn by itself. */
public class AttachmentItem extends Item {
	private final EquipmentSlot slot;
	private final String note;

	public AttachmentItem(Properties properties, EquipmentSlot slot, String note) {
		super(properties);
		this.slot = slot;
		this.note = note;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		ItemStack worn = player.getItemBySlot(this.slot);

		if (worn.isEmpty() || worn.getItem() instanceof AttachmentItem) {
			// Nothing to strap onto: put it on by itself (or swap it).
			return super.use(level, player, hand);
		}

		if (!Gear.canHost(worn, held, this.slot)) {
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.sendOverlayMessage(Component.translatable("message.blockarms.cannot_attach"));
			}

			return InteractionResult.FAIL;
		}

		if (!level.isClientSide()) {
			Gear.attach(worn, held);
			held.shrink(1);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ATTACH, SoundSource.PLAYERS, 1.0F, 1.0F);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable(this.note).withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("tooltip.blockarms.attach").withStyle(ChatFormatting.DARK_GRAY));
	}
}

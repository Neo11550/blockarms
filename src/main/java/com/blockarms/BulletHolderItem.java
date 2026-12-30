package com.blockarms;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** A pouch for eight stacks of ammunition. Guns reload straight out of it. */
public class BulletHolderItem extends Item {
	public static final int SLOTS = 8;

	public BulletHolderItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			ItemStack stack = player.getItemInHand(hand);
			player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new BulletHolderMenu(id, inventory, stack),
					stack.getHoverName()));
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		int rounds = 0;

		for (ItemStack inside : Ammo.contents(stack)) {
			rounds += inside.getCount();
		}

		lines.accept(Component.translatable("tooltip.blockarms.holder.rounds", rounds).withStyle(ChatFormatting.GOLD));

		for (AmmoType type : AmmoType.values()) {
			int count = 0;

			for (ItemStack inside : Ammo.contents(stack)) {
				if (inside.getItem() == type.item()) {
					count += inside.getCount();
				}
			}

			if (count > 0) {
				lines.accept(Component.literal(" " + count + " x ")
						.append(Component.translatable(type.item().getDescriptionId())).withStyle(ChatFormatting.GRAY));
			}
		}

		lines.accept(Component.translatable("tooltip.blockarms.holder.use").withStyle(ChatFormatting.DARK_GRAY));
	}
}

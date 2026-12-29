package com.blockarms.radio;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Right-click to open the radio panel. */
public class WalkieTalkieItem extends Item {
	/** Set by the client, which is the only side with a screen to open. */
	public static Runnable openPanel = () -> {
	};

	public WalkieTalkieItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			openPanel.run();
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.radio.channel", Radio.channel(stack)).withStyle(ChatFormatting.GREEN));
		lines.accept(Component.translatable("tooltip.blockarms.radio.use").withStyle(ChatFormatting.DARK_GRAY));
	}
}

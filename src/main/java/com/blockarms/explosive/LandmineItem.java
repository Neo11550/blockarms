package com.blockarms.explosive;

import java.util.function.Consumer;

import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Right-click the top of a block to lay a mine there. */
public class LandmineItem extends Item {
	public LandmineItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();

		if (player == null || context.getClickedFace() != Direction.UP) {
			return InteractionResult.PASS;
		}

		if (context.getLevel() instanceof ServerLevel level) {
			Vec3 at = context.getClickLocation();
			LandmineEntity mine = Explosives.LANDMINE_ENTITY.create(level, EntitySpawnReason.SPAWN_ITEM_USE);

			if (mine == null) {
				return InteractionResult.FAIL;
			}

			mine.lay(at, player);

			// One mine to a spot.
			if (!level.getEntitiesOfClass(LandmineEntity.class, mine.getBoundingBox()).isEmpty()) {
				return InteractionResult.FAIL;
			}

			level.addFreshEntity(mine);
			level.playSound(null, at.x, at.y, at.z, ModSounds.ATTACH, SoundSource.BLOCKS, 1.0F, 0.7F);

			if (!player.hasInfiniteMaterials()) {
				context.getItemInHand().shrink(1);
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.landmine").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("tooltip.blockarms.landmine.back").withStyle(ChatFormatting.DARK_GRAY));
	}
}

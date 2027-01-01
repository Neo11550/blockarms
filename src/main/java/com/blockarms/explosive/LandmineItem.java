package com.blockarms.explosive;

import java.util.function.Consumer;

import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Right-click the ground, or the grass on it, to lay a mine there. */
public class LandmineItem extends Item {
	public LandmineItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();

		if (player == null) {
			return InteractionResult.PASS;
		}

		Level world = context.getLevel();
		BlockPos ground = context.getClickedPos();
		boolean throughPlant = false;

		// Grass, flowers and thin snow are usually what gets clicked outdoors: the mine goes on the ground under them.
		for (int i = 0; i < 2 && world.getBlockState(ground).getCollisionShape(world, ground).isEmpty(); i++) {
			ground = ground.below();
			throughPlant = true;
		}

		VoxelShape shape = world.getBlockState(ground).getCollisionShape(world, ground);

		if (shape.isEmpty() || !throughPlant && context.getClickedFace() != Direction.UP
				|| !world.getFluidState(ground.above()).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (world instanceof ServerLevel level) {
			Vec3 click = context.getClickLocation();
			Vec3 at = new Vec3(Mth.clamp(click.x, ground.getX(), ground.getX() + 1.0), ground.getY() + shape.max(Direction.Axis.Y),
					Mth.clamp(click.z, ground.getZ(), ground.getZ() + 1.0));
			LandmineEntity mine = Explosives.LANDMINE_ENTITY.create(level, EntitySpawnReason.SPAWN_ITEM_USE);

			if (mine == null) {
				return InteractionResult.FAIL;
			}

			mine.lay(at, player);

			// One mine to a spot.
			if (!level.getEntitiesOfClass(LandmineEntity.class, mine.getBoundingBox()).isEmpty()) {
				return InteractionResult.FAIL;
			}

			// Clear away loose grass and snow, so the mine can be seen and walked onto.
			for (BlockPos pos = ground.above(); pos.getY() <= ground.getY() + 2; pos = pos.above()) {
				BlockState cover = level.getBlockState(pos);

				if (!cover.isAir() && cover.canBeReplaced() && cover.getFluidState().isEmpty()) {
					level.destroyBlock(pos, true, player);
				}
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

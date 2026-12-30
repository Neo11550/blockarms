package com.blockarms;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Finds rounds in the inventory, both loose and inside Bullet Holders. */
public final class Ammo {
	public static int count(Player player, AmmoType type) {
		Item ammo = type.item();
		Inventory inventory = player.getInventory();
		int total = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.getItem() == ammo) {
				total += stack.getCount();
			} else if (stack.getItem() instanceof BulletHolderItem) {
				for (ItemStack inside : contents(stack)) {
					if (inside.getItem() == ammo) {
						total += inside.getCount();
					}
				}
			}
		}

		return total;
	}

	/** Removes up to {@code wanted} rounds, emptying Bullet Holders first. Returns how many were taken. */
	static int take(Player player, AmmoType type, int wanted) {
		Item ammo = type.item();
		Inventory inventory = player.getInventory();
		int taken = 0;

		for (int slot = 0; slot < inventory.getContainerSize() && taken < wanted; slot++) {
			ItemStack holder = inventory.getItem(slot);

			if (holder.getItem() instanceof BulletHolderItem) {
				NonNullList<ItemStack> inside = contents(holder);
				int before = taken;

				for (ItemStack stack : inside) {
					if (stack.getItem() == ammo && taken < wanted) {
						int amount = Math.min(wanted - taken, stack.getCount());
						stack.shrink(amount);
						taken += amount;
					}
				}

				if (taken != before) {
					holder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(inside));
				}
			}
		}

		for (int slot = 0; slot < inventory.getContainerSize() && taken < wanted; slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.getItem() == ammo) {
				int amount = Math.min(wanted - taken, stack.getCount());
				stack.shrink(amount);
				taken += amount;
			}
		}

		return taken;
	}

	/** A copy of the eight stacks inside a Bullet Holder. */
	public static NonNullList<ItemStack> contents(ItemStack holder) {
		NonNullList<ItemStack> list = NonNullList.withSize(BulletHolderItem.SLOTS, ItemStack.EMPTY);
		holder.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(list);
		return list;
	}

	private Ammo() {
	}
}

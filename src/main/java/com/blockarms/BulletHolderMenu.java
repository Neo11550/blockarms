package com.blockarms;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** The eight ammunition slots of a Bullet Holder. */
public class BulletHolderMenu extends AbstractContainerMenu {
	/** Inventory index of the off hand. */
	private static final int OFF_HAND = 40;

	private final SimpleContainer contents = new SimpleContainer(BulletHolderItem.SLOTS);
	/** The holder being edited; null on the client. */
	private final ItemStack holder;
	/** Where the holder sits, so it cannot be moved while open. */
	private final int holderSlot;

	/** Client side: the server fills the slots in. */
	public BulletHolderMenu(int id, Inventory inventory) {
		this(id, inventory, null);
	}

	BulletHolderMenu(int id, Inventory inventory, ItemStack holder) {
		super(ModMenus.BULLET_HOLDER, id);
		this.holder = holder;
		ItemStack main = inventory.player.getMainHandItem();
		this.holderSlot = (holder == null ? main.getItem() instanceof BulletHolderItem : holder == main)
				? inventory.getSelectedSlot() : OFF_HAND;

		if (holder != null) {
			NonNullList<ItemStack> saved = Ammo.contents(holder);

			for (int i = 0; i < BulletHolderItem.SLOTS; i++) {
				this.contents.setItem(i, saved.get(i));
			}
		}

		for (int i = 0; i < BulletHolderItem.SLOTS; i++) {
			addSlot(new Slot(this.contents, i, 17 + i * 18, 20) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return isAmmo(stack);
				}

				@Override
				public void setChanged() {
					super.setChanged();
					save();
				}
			});
		}

		addStandardInventorySlots(inventory, 8, 54);
	}

	private static boolean isAmmo(ItemStack stack) {
		for (AmmoType type : AmmoType.values()) {
			if (stack.getItem() == type.item()) {
				return true;
			}
		}

		return false;
	}

	/** Writes the slots back onto the holder after every change. */
	private void save() {
		if (this.holder == null) {
			return;
		}

		NonNullList<ItemStack> list = NonNullList.withSize(BulletHolderItem.SLOTS, ItemStack.EMPTY);

		for (int i = 0; i < BulletHolderItem.SLOTS; i++) {
			list.set(i, this.contents.getItem(i).copy());
		}

		this.holder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);

		if (!slot.hasItem() || isHolderSlot(slot)) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < BulletHolderItem.SLOTS) {
			if (!moveItemStackTo(stack, BulletHolderItem.SLOTS, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!isAmmo(stack) || !moveItemStackTo(stack, 0, BulletHolderItem.SLOTS, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		save();
		return original;
	}

	private boolean isHolderSlot(Slot slot) {
		return slot.container instanceof Inventory && slot.getContainerSlot() == this.holderSlot;
	}

	@Override
	public void clicked(int index, int button, ContainerInput input, Player player) {
		if (index >= 0 && index < this.slots.size() && isHolderSlot(this.slots.get(index))) {
			return;
		}

		// Number keys must not swap the holder away from under us.
		if (input == ContainerInput.SWAP && button == this.holderSlot) {
			return;
		}

		super.clicked(index, button, input, player);
		save();
	}

	@Override
	public boolean stillValid(Player player) {
		return this.holder == null || player.getInventory().getItem(this.holderSlot) == this.holder;
	}
}

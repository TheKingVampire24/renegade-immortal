package com.renegadeimmortal.menu;

import com.renegadeimmortal.block.CultivationChamberBlock;
import com.renegadeimmortal.init.ModBlocks;
import com.renegadeimmortal.init.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CultivationChamberMenu extends AbstractContainerMenu {
    private final CultivationChamberBlock.CultivationChamberBlockEntity chamber;
    private final Level level;
    private final BlockPos pos;

    public CultivationChamberMenu(int containerId, Inventory playerInventory, CultivationChamberBlock.CultivationChamberBlockEntity chamber) {
        super(ModMenus.CULTIVATION_CHAMBER.get(), containerId);
        this.chamber = chamber;
        this.level = playerInventory.player.level();
        this.pos = chamber.getBlockPos();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    public CultivationChamberMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(containerId, playerInventory, getChamber(playerInventory.player.level(), buf.readBlockPos()));
    }

    private static CultivationChamberBlock.CultivationChamberBlockEntity getChamber(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CultivationChamberBlock.CultivationChamberBlockEntity chamber) {
            return chamber;
        }
        throw new IllegalStateException("Not a cultivation chamber block entity");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, pos), player, ModBlocks.CULTIVATION_CHAMBER.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();
            if (index < 27) {
                if (!moveItemStackTo(originalStack, 27, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!moveItemStackTo(originalStack, 0, 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (originalStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    public CultivationChamberBlock.CultivationChamberBlockEntity getChamber() {
        return chamber;
    }
}
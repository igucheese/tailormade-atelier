package com.tailormade.tailor.entities.blockentities;

import com.tailormade.tailor.registries.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class HangerEntity extends BlockEntity {
    public static final int SLOT_COUNT = 3;
    private NonNullList<ItemStack> slots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private String direction = "north";

    public HangerEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HANGER_BLOCK_ENTITY.get(), pos, state);
    }

    public List<ItemStack> getStacks() { return slots; }
    public ItemStack get(int slot) { return slots.get(slot); }
    public boolean isSlotEmpty(int slot) { return slots.get(slot).isEmpty(); }

    public String getDirection() { return direction; }
    public void setDirection(String d) { direction = d; }

    public void set(int slot, ItemStack s) {
        slots.set(slot, s.copy());
        sync();
    }

    public ItemStack take(int slot) {
        ItemStack s = slots.get(slot);
        slots.set(slot, ItemStack.EMPTY);
        sync();
        return s;
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        ContainerHelper.saveAllItems(tag, slots, reg);
        tag.putString("direction", direction);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        slots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, slots, reg);
        direction = tag.getString("direction");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveWithoutMetadata(reg); }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}

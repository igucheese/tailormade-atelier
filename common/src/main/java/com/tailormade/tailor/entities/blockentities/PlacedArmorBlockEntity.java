package com.tailormade.tailor.entities.blockentities;

import com.tailormade.tailor.registries.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class PlacedArmorBlockEntity extends BlockEntity {
    private final List<ItemStack> stacks = new ArrayList<>();

    public PlacedArmorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLACED_ARMOR_ENTITY.get(), pos, state);
    }

    public List<ItemStack> getStacks() { return stacks; }
    public int size() { return stacks.size(); }

    public void push(ItemStack s) { stacks.add(s.copy()); sync(); }

    public ItemStack pop() {
        ItemStack top = stacks.remove(stacks.size() - 1);
        sync();
        return top;
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        ListTag list = new ListTag();
        for (ItemStack s : stacks) list.add(s.save(reg));
        tag.put("Stacks", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        stacks.clear();
        if (tag.contains("Stacks", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Stacks", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ItemStack s = ItemStack.parseOptional(reg, list.getCompound(i));
                if (!s.isEmpty()) stacks.add(s);
            }
        } else if (tag.contains("Stack")) {
            ItemStack s = ItemStack.parseOptional(reg, tag.getCompound("Stack"));
            if (!s.isEmpty()) stacks.add(s);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveWithoutMetadata(reg); }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}

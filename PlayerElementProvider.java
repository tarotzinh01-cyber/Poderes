package com.elementalmastery.capability;

import com.elementalmastery.data.PlayerElementData;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerElementProvider implements ICapabilitySerializable<CompoundTag> {
    private final PlayerElementData data = new PlayerElementData();
    private LazyOptional<PlayerElementData> optional = LazyOptional.of(() -> data);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        return ModCapabilities.ELEMENT_DATA.orEmpty(capability, optional);
    }

    public void invalidate() {
        optional.invalidate();
        // Recriado para que reviveCaps() (usado no Clone) volte a encontrar os dados.
        optional = LazyOptional.of(() -> data);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        data.load(tag);
    }
}

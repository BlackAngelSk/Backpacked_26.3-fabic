package com.mrcrayfish.backpacked.core;

import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.common.augment.SavedAugments;
import com.mrcrayfish.backpacked.common.backpack.CosmeticProperties;
import com.mrcrayfish.backpacked.common.backpack.UnlockableSlots;
import com.mrcrayfish.backpacked.inventory.BackpackStorage;
import com.mrcrayfish.backpacked.util.Utils;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import net.minecraft.core.component.DataComponentType;

import java.util.List;

/**
 * Author: MrCrayfish
 */
@RegistryContainer
public class ModDataComponents
{
    public static final RegistryEntry<DataComponentType<CosmeticProperties>> COSMETIC_PROPERTIES = RegistryEntry.dataComponentType(Utils.id("cosmetic_properties"), builder -> {
        return builder.persistent(CosmeticProperties.CODEC).networkSynchronized(CosmeticProperties.STREAM_CODEC);
    });

    public static final RegistryEntry<DataComponentType<UnlockableSlots>> UNLOCKABLE_SLOTS = RegistryEntry.dataComponentType(Utils.id("unlockable_slots"), builder -> {
        return builder.persistent(UnlockableSlots.CODEC).networkSynchronized(UnlockableSlots.STREAM_CODEC);
    });

    public static final RegistryEntry<DataComponentType<UnlockableSlots>> UNLOCKABLE_AUGMENT_BAYS = RegistryEntry.dataComponentType(Utils.id("unlockable_augment_bays"), builder -> {
        return builder.persistent(UnlockableSlots.CODEC).networkSynchronized(UnlockableSlots.STREAM_CODEC);
    });

    /**
     * Stores the actual contents of a backpack. This exists separately from the vanilla container
     * component because vanilla item stack serialization only supports counts up to 99, while the
     * capacity augment can push slots well beyond that.
     */
    public static final RegistryEntry<DataComponentType<List<BackpackStorage.Entry>>> STORED_ITEMS = RegistryEntry.dataComponentType(Utils.id("stored_items"), builder -> {
        return builder.persistent(BackpackStorage.LIST_CODEC).networkSynchronized(BackpackStorage.LIST_STREAM_CODEC);
    });

    public static final RegistryEntry<DataComponentType<Augments>> AUGMENTS = RegistryEntry.dataComponentType(Utils.id("augments"), builder -> {
        return builder.persistent(Augments.CODEC).networkSynchronized(Augments.STREAM_CODEC);
    });

    public static final RegistryEntry<DataComponentType<SavedAugments>> SAVED_AUGMENTS = RegistryEntry.dataComponentType(Utils.id("saved_augments"), builder -> {
        return builder.persistent(SavedAugments.CODEC).networkSynchronized(SavedAugments.STREAM_CODEC);
    });
}

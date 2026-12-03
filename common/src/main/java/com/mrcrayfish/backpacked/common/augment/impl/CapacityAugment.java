package com.mrcrayfish.backpacked.common.augment.impl;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.util.Utils;
import net.minecraft.network.codec.StreamCodec;

/**
 * Doubles the stack capacity of every backpack slot. This augment is stackable: each additional
 * copy doubles the capacity again. Only three copies are active, so the maximum multiplier
 * is x8.
 */
public class CapacityAugment implements Augment<CapacityAugment>
{
    public static final CapacityAugment INSTANCE = new CapacityAugment();
    public static final AugmentType<CapacityAugment> TYPE = new AugmentType<>(
        Utils.id("capacity"),
        MapCodec.unit(INSTANCE),
        StreamCodec.unit(INSTANCE),
        () -> INSTANCE
    );

    @Override
    public AugmentType<CapacityAugment> type()
    {
        return TYPE;
    }

    @Override
    public boolean stackable()
    {
        return true;
    }
}

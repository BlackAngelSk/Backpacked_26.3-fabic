package com.mrcrayfish.backpacked.inventory;

import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.common.augment.Augments;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * The client side mirror of a backpack inventory. Overrides the stack size using the backpack's
 * capacity augments, so oversized stacks sync from the server without being clamped.
 */
public class ClientBackpackContainer extends SimpleContainer
{
    private Augments augments;

    public ClientBackpackContainer(int size, Augments augments)
    {
        super(size);
        this.augments = augments;
    }

    public void setAugments(Augments augments)
    {
        this.augments = augments;
    }

    @Override
    public int getMaxStackSize(ItemStack stack)
    {
        return BackpackHelper.getMaxStackSize(stack, this.augments);
    }
}

package com.mrcrayfish.backpacked.common;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Interface implemented on item entities, allowing access to the target field which determines
 * who is allowed to pick up the item entity.
 */
public interface ItemEntityAccess
{
    /**
     * @return the uuid of the player allowed to pick up this item, or null if anyone can
     */
    @Nullable
    UUID backpacked$getTarget();
}

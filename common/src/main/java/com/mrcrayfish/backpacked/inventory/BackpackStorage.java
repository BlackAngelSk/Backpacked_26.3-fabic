package com.mrcrayfish.backpacked.inventory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.backpacked.core.ModDataComponents;
import com.mrcrayfish.backpacked.inventory.container.UnlockableContainer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

/**
 * Storage helpers for backpack contents.
 * <p>
 * Minecraft's own item stack codec only permits a count of up to 99, which is lower than the
 * capacity the capacity augment can reach. Backpacks therefore persist their contents in a
 * custom component using an extended count range. The vanilla {@code minecraft:container}
 * component is kept updated as a mirror whenever all stacks fit within the vanilla limit, so
 * tooltips and third party mods still see the contents.
 */
public final class BackpackStorage
{
    /**
     * The maximum amount of items a single slot may hold. This must stay in sync with the count
     * range of {@link #WIDE_STACK_CODEC}.
     */
    public static final int MAX_STACK_COUNT = 4096;

    /**
     * The highest count allowed in vanilla item stack serialization.
     */
    public static final int VANILLA_STACK_LIMIT = 99;

    public static final MapCodec<ItemStack> WIDE_STACK_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Item.CODEC_WITH_BOUND_COMPONENTS.fieldOf("id").forGetter(ItemStack::typeHolder),
        ExtraCodecs.optionalAlwaysPresentFieldOf(ExtraCodecs.intRange(1, MAX_STACK_COUNT), "count", 1).forGetter(ItemStack::getCount),
        DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
    ).apply(instance, ItemStack::new));

    public static final Codec<Entry> ENTRY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.optionalAlwaysPresentFieldOf(ExtraCodecs.UNSIGNED_BYTE, "Slot", 0).forGetter(Entry::slot),
        WIDE_STACK_CODEC.forGetter(Entry::stack)
    ).apply(instance, Entry::new));

    public static final Codec<List<Entry>> LIST_CODEC = ENTRY_CODEC.listOf();

    public static final StreamCodec<RegistryFriendlyByteBuf, Entry> ENTRY_STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, Entry::slot,
        ItemStack.STREAM_CODEC, Entry::stack,
        Entry::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> LIST_STREAM_CODEC = ENTRY_STREAM_CODEC.apply(ByteBufCodecs.list(256));

    private BackpackStorage() {}

    /**
     * Writes the given items as the backpack's stored contents, updating the vanilla container
     * mirror when possible.
     *
     * @param backpack the backpack item stack
     * @param items    the items to store
     */
    public static void storeItems(ItemStack backpack, List<ItemStack> items)
    {
        if(backpack.isEmpty())
            return;

        List<Entry> entries = new ArrayList<>();
        for(int i = 0; i < items.size(); i++)
        {
            ItemStack stack = items.get(i);
            if(!stack.isEmpty())
            {
                entries.add(new Entry(i, stack));
            }
        }
        backpack.set(ModDataComponents.STORED_ITEMS.get(), entries);
        updateVanillaMirror(backpack, items);
    }

    public static void storeItems(ItemStack backpack, UnlockableContainer container)
    {
        storeItems(backpack, container.getItems());
    }

    /**
     * Updates the vanilla container component to mirror the backpack contents, but only when
     * every stack fits within the vanilla serialization limit. Otherwise the component is
     * removed since it would be impossible to save or sync.
     *
     * @param backpack the backpack item stack
     * @param items    the current items
     */
    public static void updateVanillaMirror(ItemStack backpack, List<ItemStack> items)
    {
        boolean fitsVanilla = true;
        for(ItemStack stack : items)
        {
            if(!stack.isEmpty() && stack.getCount() > VANILLA_STACK_LIMIT)
            {
                fitsVanilla = false;
                break;
            }
        }

        if(fitsVanilla)
        {
            backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        }
        else
        {
            backpack.remove(DataComponents.CONTAINER);
        }
    }

    /**
     * Loads the backpack contents into the destination list. Falls back to the vanilla container
     * component to migrate saves created by older versions of the mod.
     *
     * @param backpack    the backpack item stack
     * @param destination the destination list, must be sized to the backpack slot count
     */
    public static void loadInto(ItemStack backpack, NonNullList<ItemStack> destination)
    {
        for(int i = 0; i < destination.size(); i++)
        {
            destination.set(i, ItemStack.EMPTY);
        }

        List<Entry> entries = backpack.get(ModDataComponents.STORED_ITEMS.get());
        if(entries == null)
        {
            ItemContainerContents contents = backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            contents.copyInto(destination);
            return;
        }

        for(Entry entry : entries)
        {
            if(entry.slot() >= 0 && entry.slot() < destination.size())
            {
                destination.set(entry.slot(), entry.stack());
            }
        }
    }

    public static void loadInto(ItemStack backpack, UnlockableContainer container)
    {
        loadInto(backpack, container.getItems());
    }

    public record Entry(int slot, ItemStack stack) {}
}

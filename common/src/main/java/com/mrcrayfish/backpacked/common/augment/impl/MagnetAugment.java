package com.mrcrayfish.backpacked.common.augment.impl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.backpacked.Config;
import com.mrcrayfish.backpacked.client.LabelAndDescription;
import com.mrcrayfish.backpacked.common.FilterableItems;
import com.mrcrayfish.backpacked.common.ItemCollection;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.inventory.BackpackInventory;
import com.mrcrayfish.backpacked.util.Utils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

/**
 * Pulls items from the surrounding area towards the player and funnels them directly into the
 * backpack. Works like funnelling, but with a pickup range and configurable collection modes.
 */
public record MagnetAugment(ItemCollection filters, Mode mode) implements Augment<MagnetAugment>, FilterableItems<MagnetAugment>
{
    public static final AugmentType<MagnetAugment> TYPE = new AugmentType<>(
        Utils.id("magnet"),
        RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemCollection.CODEC.fieldOf("filters").orElse(ItemCollection.EMPTY).forGetter(MagnetAugment::filters),
            Mode.CODEC.fieldOf("mode").orElse(Mode.ALL).forGetter(MagnetAugment::mode)
        ).apply(instance, MagnetAugment::new)),
        StreamCodec.composite(
            ItemCollection.STREAM_CODEC,
            MagnetAugment::filters,
            Mode.STREAM_CODEC,
            MagnetAugment::mode,
            MagnetAugment::new
        ),
        () -> new MagnetAugment(ItemCollection.EMPTY, Mode.ALL)
    );

    /**
     * The radius in blocks, inflated from the player's bounding box, that items are pulled from.
     */
    public static final double PICKUP_RADIUS = 4.0D;

    public MagnetAugment
    {
        filters = filters.limit(Config.AUGMENTS.funnelling.maxFilters.get());
    }

    @Override
    public AugmentType<MagnetAugment> type()
    {
        return TYPE;
    }

    @Override
    public MagnetAugment addItemFilter(Item item)
    {
        return new MagnetAugment(this.filters.add(item), this.mode);
    }

    @Override
    public MagnetAugment removeItemFilter(Item item)
    {
        return new MagnetAugment(this.filters.remove(item), this.mode);
    }

    @Override
    public boolean isFilteringItem(Item item)
    {
        return this.filters.has(item);
    }

    @Override
    public boolean isFilterFull()
    {
        return this.filters.ids().size() >= Config.AUGMENTS.funnelling.maxFilters.get();
    }

    public MagnetAugment setMode(Mode mode)
    {
        return new MagnetAugment(this.filters, mode);
    }

    /**
     * Determines whether the given stack should be pulled in and collected by this augment.
     *
     * @param stack     the stack being collected
     * @param inventory the inventory of the backpack this augment is equipped in
     * @return true if the stack should be collected
     */
    public boolean test(ItemStack stack, BackpackInventory inventory)
    {
        return switch(this.mode)
        {
            case ALL -> true;
            case MATCH_BACKPACK -> !inventory.findFirst(existing -> existing.is(stack.getItem())).isEmpty();
            case ALLOW -> this.filters.has(stack.getItem());
            case DISALLOW -> !this.filters.has(stack.getItem());
        };
    }

    public enum Mode implements StringRepresentable, LabelAndDescription
    {
        ALL,
        MATCH_BACKPACK,
        ALLOW,
        DISALLOW;

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        public static final StreamCodec<FriendlyByteBuf, Mode> STREAM_CODEC = StreamCodec.of(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(Mode.class));
        private static final String LANGUAGE_KEY = "augment.backpacked.magnet.mode";

        private final Component name;
        private final Component tooltip;

        Mode()
        {
            this.name = Component.translatable("%s.%s".formatted(LANGUAGE_KEY, this.getSerializedName()));
            this.tooltip = Component.translatable("%s.%s.tooltip".formatted(LANGUAGE_KEY, this.getSerializedName()));
        }

        @Override
        public String getSerializedName()
        {
            return this.name().toLowerCase(Locale.ROOT);
        }

        @Override
        public Component label()
        {
            return this.name;
        }

        @Override
        public Component description()
        {
            return this.tooltip;
        }
    }
}

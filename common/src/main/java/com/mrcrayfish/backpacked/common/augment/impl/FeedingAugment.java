package com.mrcrayfish.backpacked.common.augment.impl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.backpacked.Config;
import com.mrcrayfish.backpacked.client.LabelAndDescription;
import com.mrcrayfish.backpacked.common.FilterableItems;
import com.mrcrayfish.backpacked.common.ItemCollection;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.util.Utils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.function.Predicate;

/**
 * Feeds the player automatically from food stored in the backpack. The waste limit determines
 * how much of a food's value is allowed to be wasted, and feeding can also trigger immediately
 * when the player is hurt.
 */
public record FeedingAugment(Waste waste, boolean feedWhenHurt, ItemCollection filters) implements Augment<FeedingAugment>, FilterableItems<FeedingAugment>
{
    public static final AugmentType<FeedingAugment> TYPE = new AugmentType<>(
        Utils.id("feeding"),
        RecordCodecBuilder.mapCodec(instance -> instance.group(
            Waste.CODEC.fieldOf("waste").orElse(Waste.HALF).forGetter(FeedingAugment::waste),
            Codec.BOOL.fieldOf("feed_when_hurt").orElse(true).forGetter(FeedingAugment::feedWhenHurt),
            ItemCollection.CODEC.fieldOf("filters").orElse(ItemCollection.EMPTY).forGetter(FeedingAugment::filters)
        ).apply(instance, FeedingAugment::new)),
        StreamCodec.composite(
            Waste.STREAM_CODEC,
            FeedingAugment::waste,
            StreamCodec.of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean),
            FeedingAugment::feedWhenHurt,
            ItemCollection.STREAM_CODEC,
            FeedingAugment::filters,
            FeedingAugment::new
        ),
        () -> new FeedingAugment(Waste.HALF, true, ItemCollection.EMPTY)
    );

    /**
     * Tests if the given item is food which can be fed to a player.
     */
    public static final Predicate<Item> IS_FOOD = item -> {
        ItemStack stack = item.getDefaultInstance();
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food != null && food.nutrition() > 0 && stack.get(DataComponents.CONSUMABLE) != null;
    };

    public FeedingAugment
    {
        filters = filters.limit(Config.AUGMENTS.funnelling.maxFilters.get());
    }

    @Override
    public AugmentType<FeedingAugment> type()
    {
        return TYPE;
    }

    @Override
    public FeedingAugment addItemFilter(Item item)
    {
        return new FeedingAugment(this.waste, this.feedWhenHurt, this.filters.add(item));
    }

    @Override
    public FeedingAugment removeItemFilter(Item item)
    {
        return new FeedingAugment(this.waste, this.feedWhenHurt, this.filters.remove(item));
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

    public FeedingAugment setWaste(Waste waste)
    {
        return new FeedingAugment(waste, this.feedWhenHurt, this.filters);
    }

    public FeedingAugment setFeedWhenHurt(boolean feedWhenHurt)
    {
        return new FeedingAugment(this.waste, feedWhenHurt, this.filters);
    }

    /**
     * Tests if the given stack is food which this augment is allowed to feed.
     *
     * @param stack the stack to test
     * @return true if the stack can be fed
     */
    public boolean test(ItemStack stack)
    {
        if(stack.isEmpty() || !IS_FOOD.test(stack.getItem()))
            return false;
        return this.filters.ids().isEmpty() || this.filters.has(stack.getItem());
    }

    /**
     * Determines whether the given stack should be fed to the player right now, taking the
     * waste limit and the hurt state of the player into account.
     *
     * @param player the player to feed
     * @param stack  the stack to test
     * @param hurt   true if the player's health is not full
     * @return true if the stack should be fed
     */
    public boolean shouldFeed(Player player, ItemStack stack, boolean hurt)
    {
        if(!this.test(stack))
            return false;
        if(hurt && this.feedWhenHurt)
            return true;
        FoodProperties food = stack.get(DataComponents.FOOD);
        if(food == null)
            return false;
        int missing = 20 - player.getFoodData().getFoodLevel();
        return missing * 100 >= food.nutrition() * this.waste.percentage();
    }

    public enum Waste implements StringRepresentable, LabelAndDescription
    {
        NONE(0),
        QUARTER(25),
        HALF(50),
        THREE_QUARTERS(75),
        FULL(100);

        public static final Codec<Waste> CODEC = StringRepresentable.fromEnum(Waste::values);
        public static final StreamCodec<FriendlyByteBuf, Waste> STREAM_CODEC = StreamCodec.of(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(Waste.class));
        private static final String LANGUAGE_KEY = "augment.backpacked.feeding.waste";

        private final int percentage;
        private final Component name;
        private final Component tooltip;

        Waste(int percentage)
        {
            this.percentage = percentage;
            this.name = Component.translatable("%s.%s".formatted(LANGUAGE_KEY, this.getSerializedName()));
            this.tooltip = Component.translatable("%s.%s.tooltip".formatted(LANGUAGE_KEY, this.getSerializedName()));
        }

        public int percentage()
        {
            return this.percentage;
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

package com.mrcrayfish.backpacked.datagen;

import com.mrcrayfish.backpacked.core.ModBlocks;
import com.mrcrayfish.backpacked.core.ModItems;
import com.mrcrayfish.backpacked.platform.Services;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import java.util.Set;

/**
 * Author: MrCrayfish
 */
public class RecipeGen extends RecipeProvider
{
    public RecipeGen(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput)
    {
        super(recipeOutput, advancementOutput);
    }

    /**
     * Creates the bootstrap that registers the mod's recipes and their unlock
     * advancements. Since Minecraft 26.3, both are reloadable datapack registries, so
     * provisioning happens through a multi registry bootstrap instead of a recipe
     * provider runner.
     *
     * @return a multi registry bootstrap for the recipe and advancement registries
     */
    public static MultiRegistryBootstrap create()
    {
        return new MultiRegistryBootstrap()
        {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries()
            {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(MultiRegistryBootstrap.BootstrapGetter registries)
            {
                new RecipeGen(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }

    @Override
    public void buildRecipes()
    {
        this.backpack();
        this.backpackShelf(Items.OAK_LOG, Items.OAK_SLAB, ModBlocks.OAK_BACKPACK_SHELF.get());
        this.backpackShelf(Items.SPRUCE_LOG, Items.SPRUCE_SLAB, ModBlocks.SPRUCE_BACKPACK_SHELF.get());
        this.backpackShelf(Items.BIRCH_LOG, Items.BIRCH_SLAB, ModBlocks.BIRCH_BACKPACK_SHELF.get());
        this.backpackShelf(Items.JUNGLE_LOG, Items.JUNGLE_SLAB, ModBlocks.JUNGLE_BACKPACK_SHELF.get());
        this.backpackShelf(Items.DARK_OAK_LOG, Items.DARK_OAK_SLAB, ModBlocks.DARK_OAK_BACKPACK_SHELF.get());
        this.backpackShelf(Items.ACACIA_LOG, Items.ACACIA_SLAB, ModBlocks.ACACIA_BACKPACK_SHELF.get());
        this.backpackShelf(Items.CRIMSON_STEM, Items.CRIMSON_SLAB, ModBlocks.CRIMSON_BACKPACK_SHELF.get());
        this.backpackShelf(Items.WARPED_STEM, Items.WARPED_SLAB, ModBlocks.WARPED_BACKPACK_SHELF.get());
        this.backpackShelf(Items.CHERRY_LOG, Items.CHERRY_SLAB, ModBlocks.CHERRY_BACKPACK_SHELF.get());
        this.backpackShelf(Items.PALE_OAK_LOG, Items.PALE_OAK_SLAB, ModBlocks.PALE_OAK_BACKPACK_SHELF.get());
        this.backpackDock();
    }

    private void backpack()
    {
        this.shaped(RecipeCategory.TOOLS, ModItems.BACKPACK.get())
            .pattern("LLL")
            .pattern("SIS")
            .pattern("LLL")
            .define('L', Services.PLATFORM.getLeatherItemTag())
            .define('S', Services.PLATFORM.getStringItemTag())
            .define('I', Services.PLATFORM.getIronIngotItemTag())
            .unlockedBy("has_leather", this.has(Services.PLATFORM.getLeatherItemTag()))
            .unlockedBy("has_string", this.has(Services.PLATFORM.getStringItemTag()))
            .unlockedBy("has_iron_ingot", this.has(Services.PLATFORM.getIronIngotItemTag()))
            .save(this.output);
    }

    private void backpackShelf(ItemLike log, ItemLike slab, ItemLike craftedItem)
    {
        this.shaped(RecipeCategory.DECORATIONS, craftedItem, 4)
            .pattern("LHL")
            .pattern("S S")
            .define('L', log)
            .define('H', slab)
            .define('S', Services.PLATFORM.getWoodenRodsTag())
            .unlockedBy("has_slab", this.has(slab))
            .unlockedBy("has_stick", this.has(Items.STICK))
            .save(this.output);
    }

    private void backpackDock()
    {
        this.shaped(RecipeCategory.DECORATIONS, ModBlocks.BACKPACK_DOCK.get())
            .pattern("PCP")
            .pattern("CHC")
            .pattern("PCP")
            .define('P', ItemTags.PLANKS)
            .define('C', Services.PLATFORM.getCopperIngotItemTag())
            .define('H', Items.HOPPER)
            .unlockedBy("has_planks", this.has(ItemTags.PLANKS))
            .unlockedBy("has_copper_ingot", this.has(Services.PLATFORM.getCopperIngotItemTag()))
            .unlockedBy("has_hopper", this.has(Items.HOPPER))
            .save(this.output);
    }
}

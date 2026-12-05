package com.mrcrayfish.backpacked.client.augment.menu;

import com.mrcrayfish.backpacked.Config;
import com.mrcrayfish.backpacked.client.augment.AugmentHolder;
import com.mrcrayfish.backpacked.client.augment.AugmentSettingsMenu;
import com.mrcrayfish.backpacked.client.gui.screen.widget.BackpackButtons;
import com.mrcrayfish.backpacked.client.gui.screen.widget.Divider;
import com.mrcrayfish.backpacked.client.gui.screen.widget.ItemGrid;
import com.mrcrayfish.backpacked.client.gui.screen.widget.TitleWidget;
import com.mrcrayfish.backpacked.client.gui.screen.widget.popup.PopupMenuHandler;
import com.mrcrayfish.backpacked.common.augment.impl.FeedingAugment;
import com.mrcrayfish.backpacked.util.ScreenUtil;
import com.mrcrayfish.backpacked.util.Utils;
import com.mrcrayfish.framework.api.client.screen.widget.FrameworkEditBox;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

public class FeedingMenu extends AugmentSettingsMenu
{
    private static final Component SEARCH_HINT = Component.translatable("backpacked.gui.search_hint").withStyle(ChatFormatting.WHITE);
    private static final Component FEED_HURT_LABEL = Component.translatable("augment.backpacked.feeding.feed_when_hurt");
    private static final Component FEED_HURT_TOOLTIP = Component.translatable("augment.backpacked.feeding.feed_when_hurt.tooltip");
    private static final Component FILTERS_LABEL = Component.translatable("backpacked.gui.filters");

    private static final int MIN_CONTENT_WIDTH = 162;

    private static String lastQuery = "";

    public FeedingMenu(PopupMenuHandler handler, AugmentHolder<FeedingAugment> holder)
    {
        super(handler, menu -> {
            LinearLayout layout = LinearLayout.vertical().spacing(2);
            TitleWidget title = layout.addChild(new TitleWidget(() -> {
                int filterCount = holder.get().filters().ids().size();
                int maxFilters = Config.AUGMENTS.funnelling.maxFilters.get();
                Component amount = Component.translatable("backpacked.gui.x_of_y", filterCount, maxFilters);
                return ScreenUtil.join(" ", FILTERS_LABEL, amount);
            }, Minecraft.getInstance().font));
            Divider divider = layout.addChild(Divider.horizontal(Math.max(MIN_CONTENT_WIDTH, title.getWidth())).colour(0xFFE0CDB7));
            title.setWidth(divider.getWidth());

            ItemGrid<FeedingAugment> grid = ItemGrid.builder(holder::get, holder::update)
                .setWidth(divider.getWidth())
                .setHeight(84)
                .setInitialQuery(lastQuery)
                .setPredicate(item -> true)
                .build();

            // The waste limit controls how much of a food's value may be wasted when feeding
            layout.addChild(BackpackButtons.values(() -> holder.get().waste(), waste -> holder.update(holder.get().setWaste(waste)), waste -> {})
                .setSize(divider.getWidth(), 18)
                .build());

            int feedHurtWidth = 80;
            LinearLayout header = LinearLayout.horizontal().spacing(3);
            FrameworkEditBox searchField = FrameworkEditBox.builder()
                .setWidth(divider.getWidth() - 3 - feedHurtWidth)
                .setPadding(2, 0, 2, 0)
                .setHeight(16)
                .setIcon(Utils.id("backpack/editbox/search"), 12, 12)
                .setInitialText(lastQuery)
                .setHint(SEARCH_HINT)
                .setCallback(s -> {
                    grid.setSearchQuery(s);
                    lastQuery = s;
                })
                .setBackground(new WidgetSprites(
                    Utils.id("backpack/editbox/background"),
                    Utils.id("backpack/editbox/background_focused")
                )).build();
            header.addChild(searchField, LayoutSettings::alignVerticallyMiddle);
            header.addChild(BackpackButtons.toggle(() -> holder.get().feedWhenHurt(), feedWhenHurt -> holder.update(holder.get().setFeedWhenHurt(feedWhenHurt)), feedWhenHurt -> {})
                .setSize(feedHurtWidth, 18)
                .setSpacing(2)
                .setLabel(FEED_HURT_LABEL)
                .setTooltip(btn -> Tooltip.create(FEED_HURT_TOOLTIP))
                .build());
            layout.addChild(header);

            layout.addChild(grid);
            return layout;
        });
    }
}

package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModEntryListBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModScrollBarBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModTextBoxBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModEntryList;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.gui.components.ModTextBox;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.common.Dividend;

import java.util.List;

public class DividendPanel extends ModPanel implements Refreshable {

    private ModTextBox search;
    private ModEntryList<DividendEntry> dividends;

    public DividendPanel(int x, int y, int width, int height) {
        super(x, y, width, height);

        addModWidgets(List.of(
                () -> {
                    ModTextBoxBuilder builder = new ModTextBoxBuilder();
                    builder.bounds(5, 30, 200, 20);
                    builder.textColor(ModColors.WHITE);
                    builder.background(ModColors.BLACK);
                    builder.border(ModColors.GRAY);
                    builder.focusedBorder(ModColors.VANILLA_AQUA);
                    search = builder.build();
                    search.renderTasks.addTask("placeholder", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
                        if (search.getText().isEmpty())
                            graphics.text(ClientModHelper.font(), "Search...", search.left() + 5, search.centerY() - ClientModHelper.font().lineHeight / 2, ModColors.GRAY.color);
                    }));
                    return search;
                },
                () -> {
                    ModEntryListBuilder<DividendEntry> builder = new ModEntryListBuilder<>();
                    builder.bounds(5, 55, 220, 200);
                    builder.gap(3);
                    builder.focusEntryOnClick(false);

                    ModScrollBarBuilder barBuilder = new ModScrollBarBuilder();
                    barBuilder.background(ModColors.GRAY);
                    barBuilder.pivot(ModColors.GRAY.brighten(0.3F), ModColors.GRAY.brighten(0.7F), 3, 1.0F, ModColors.GRAY.brighten(0.85F));
                    barBuilder.bounds(0, 0, 5, 0);

                    builder.bar(barBuilder.build(), Alignment.LEFT);
                    dividends = builder.build();
                    refresh();
                    return dividends;
                }
        ));

        renderTasks.addTask("renderBackground", new ModTask<>(DefaultTaskPriorities.BACKGROUND, (graphics, mouseX, mouseY, partialTick) -> {
            graphics.fill(left(), top(), right(), bottom(), MinestreetColors.STOCK_LIST_COLOR.transparensify(0.25F).color);
        }));

        renderTasks.addTask("renderInfo", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            graphics.text(ClientModHelper.font(), "Your Dividends", centerX() - ClientModHelper.font().width("Your Dividends") / 2, top() + 5, ModColors.WHITE.color);
        }));
    }

    @Override
    public void refresh() {
        dividends.getModWidgets().clear();
        for (Dividend dividend : StockMarket.storedDividends) {
            DividendEntry entry = new DividendEntry(0, 0, dividend);
            dividends.addEntries(List.of(
                    () -> entry
            ));
        }
    }

    @Override
    public boolean focused() {
        return super.focused() || search.focused();
    }
}

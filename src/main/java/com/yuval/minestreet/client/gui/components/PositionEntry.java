package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModIconBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModIcon;
import com.buvtack.buvtackscore.client.gui.components.ModLabel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.client.Logos;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.common.Position;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class PositionEntry extends MinestreetEntry {

    private Position position;
    private boolean updated = false;

    private ModIcon logo;
    private ModLabel ticker;
    private ModLabel price;
    private ModLabel pnl;
    private ModLabel pnlPercentage;
    private ItemStack item;

    public PositionEntry(int x, int y, Position position) {
        super(x, y);
        this.position = position;

        addModWidgets(List.of(
                () -> {
                    ModIconBuilder iconBuilder = new ModIconBuilder();
                    iconBuilder.icon(Logos.logo(getTicker()));
                    iconBuilder.bounds(5, HEIGHT / 2 - 8, 16, 16);
                    logo = iconBuilder.build();
                    return logo;
                }, () -> {
                    ModLabelBuilder tickerBuilder = new ModLabelBuilder();
                    tickerBuilder.content(Component.literal(getTicker()));
                    tickerBuilder.coords(30, HEIGHT / 4 - ClientModHelper.font().lineHeight / 2);
                    tickerBuilder.textColor(ModColors.WHITE);
                    tickerBuilder.alignment(Alignment.LEFT);
                    ticker = tickerBuilder.build();
                    return ticker;
                }, () -> {
                    ModLabelBuilder priceBuilder = new ModLabelBuilder();
                    priceBuilder.content(Component.literal(MinestreetHelper.format(position.getPrice())));
                    priceBuilder.coords(30, HEIGHT * 3 / 4 - ClientModHelper.font().lineHeight / 2);
                    priceBuilder.textColor(ModColors.WHITE);
                    priceBuilder.alignment(Alignment.LEFT);
                    price = priceBuilder.build();
                    return price;
                }, () -> {
                    ModLabelBuilder pnlBuilder = new ModLabelBuilder();
                    pnlBuilder.content(Component.literal(MinestreetHelper.format(position.pnl())));
                    pnlBuilder.coords(WIDTH / 2 + 15, HEIGHT / 4 - ClientModHelper.font().lineHeight / 2);
                    pnlBuilder.textColor(ModColors.WHITE);
                    pnlBuilder.alignment(Alignment.LEFT);
                    pnl = pnlBuilder.build();
                    return pnl;
                }, () -> {
                    ModLabelBuilder pnlPercentageBuilder = new ModLabelBuilder();
                    pnlPercentageBuilder.content(Component.literal(MinestreetHelper.format(position.pnlPercentage())));
                    pnlPercentageBuilder.coords(WIDTH / 2 + 15, HEIGHT * 3 / 4 - ClientModHelper.font().lineHeight / 2);
                    pnlPercentageBuilder.textColor(ModColors.WHITE);
                    pnlPercentageBuilder.alignment(Alignment.LEFT);
                    pnlPercentage = pnlPercentageBuilder.build();
                    return pnlPercentage;
                }
        ));

        tickTasks.addTask("update", new ModTask<>(this::update));
        renderTasks.addTask("renderItem", new ModTask<>(DefaultTaskPriorities.CONTENT, this::renderItem));
    }

    private void renderItem(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.item(item, 5, height / 2 - 8);
    }

    private void update() {
        if (!updated) {
            ticker.setContent(Component.literal(getTicker()));
            logo.setIcon(Logos.logo(getTicker()));

            price.setContent(Component.literal(MinestreetHelper.format(position.getPrice())));
            pnl.setContent(Component.literal(MinestreetHelper.format(position.pnl())));
            pnlPercentage.setContent(Component.literal(MinestreetHelper.format(position.pnlPercentage())));

            pnl.setTextColor(MinestreetHelper.getColor(position.pnl()));
            pnlPercentage.setTextColor(MinestreetHelper.getColor(position.pnl()));

            updated = true;
        }
    }

    @Override
    public String getTicker() {
        return "";
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
        updated = false;
    }
}

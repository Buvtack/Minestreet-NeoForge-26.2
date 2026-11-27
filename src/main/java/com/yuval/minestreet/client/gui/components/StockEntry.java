package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModIconBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModIcon;
import com.buvtack.buvtackscore.client.gui.components.ModLabel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.google.gson.JsonObject;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.client.Logos;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.gui.screens.TradingStationScreen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class StockEntry extends MinestreetEntry {

    private JsonObject stock;
    private boolean updated = false;

    private ModIcon logo;
    private ModLabel ticker;
    private ModLabel price;
    private ModLabel change;
    private ModLabel changePercentage;

    public StockEntry(int x, int y, JsonObject stock) {
        super(x, y);
        this.stock = stock;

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
                    priceBuilder.content(Component.literal(MinestreetHelper.format(StockMarket.price(stock))));
                    priceBuilder.coords(30, HEIGHT * 3 / 4 - ClientModHelper.font().lineHeight / 2);
                    priceBuilder.textColor(ModColors.WHITE);
                    priceBuilder.alignment(Alignment.LEFT);
                    price = priceBuilder.build();
                    return price;
                }, () -> {
                    ModLabelBuilder changeBuilder = new ModLabelBuilder();
                    changeBuilder.content(Component.literal(MinestreetHelper.format(StockMarket.change(stock))));
                    changeBuilder.coords(WIDTH / 2 + 15, HEIGHT / 4 - ClientModHelper.font().lineHeight / 2);
                    changeBuilder.textColor(ModColors.WHITE);
                    changeBuilder.alignment(Alignment.LEFT);
                    change = changeBuilder.build();
                    return change;
                }, () -> {
                    ModLabelBuilder changePercentageBuilder = new ModLabelBuilder();
                    changePercentageBuilder.content(Component.literal(MinestreetHelper.format(StockMarket.changePercentage(stock))));
                    changePercentageBuilder.coords(WIDTH / 2 + 15, HEIGHT * 3 / 4 - ClientModHelper.font().lineHeight / 2);
                    changePercentageBuilder.textColor(ModColors.WHITE);
                    changePercentageBuilder.alignment(Alignment.LEFT);
                    changePercentage = changePercentageBuilder.build();
                    return changePercentage;
                }
        ));

        tickTasks.addTask("update", new ModTask<>(this::update));
    }

    private void update() {
        if (!updated) {
            ticker.setContent(Component.literal(getTicker()));
            logo.setIcon(Logos.logo(getTicker()));

            price.setContent(Component.literal(MinestreetHelper.format(StockMarket.price(stock))));
            change.setContent(Component.literal(MinestreetHelper.format(StockMarket.change(stock))));
            changePercentage.setContent(Component.literal(MinestreetHelper.format(StockMarket.changePercentage(stock)) + "%"));

            change.setTextColor(MinestreetHelper.getColor(StockMarket.change(stock)));
            changePercentage.setTextColor(MinestreetHelper.getColor(StockMarket.change(stock)));

            updated = true;
        }
    }

    @Override
    public String getTicker() {
        return StockMarket.ticker(stock);
    }

    public JsonObject getStock() {
        return stock;
    }

    public void setStock(JsonObject stock) {
        this.stock = stock;
        updated = false;
    }
}

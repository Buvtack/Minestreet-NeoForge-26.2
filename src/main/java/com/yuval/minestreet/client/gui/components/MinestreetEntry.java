package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.components.ModEntry;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.client.gui.screens.TradingStationScreen;

public abstract class MinestreetEntry extends ModEntry {

    public static final int WIDTH = 105;
    public static final int HEIGHT = 30;

    public MinestreetEntry(int x, int y) {
        super(x, y, WIDTH, HEIGHT);

        setBackgroundColor(MinestreetColors.STOCK_LIST_COLOR);
        setHoverColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.5F), 3, 1.0F);
        tickFade();
        setFocusedColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.8F));

        tickTasks.addTask("selfSelect", new ModTask<>(this::selfSelect));
    }

    protected void selfSelect() {
        if (pressed() && ClientModHelper.mouseY() >= getParentList().top() && ClientModHelper.mouseY() <= getParentList().bottom()) {
            focused = true;
            TradingStationScreen screen = MinestreetHelper.tradingScreen();
            if (screen.getSelectedEntry() != null)
                screen.getSelectedEntry().setFocused(false);

            screen.setSelectedEntry(this);
        }
    }

    public abstract String getTicker();
}

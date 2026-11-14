package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.gui.components.ModEntry;
import com.yuval.minestreet.client.gui.MinestreetColors;

public abstract class MinestreetEntry extends ModEntry {

    public static final int WIDTH = 110;
    public static final int HEIGHT = 35;

    public MinestreetEntry(int x, int y) {
        super(x, y, WIDTH, HEIGHT);

        setBackgroundColor(MinestreetColors.STOCK_LIST_COLOR);
        setHoverColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.5F), 3, 1.0F);
        tickFade();
        setFocusedColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.8F));
    }

    public abstract String getTicker();
}

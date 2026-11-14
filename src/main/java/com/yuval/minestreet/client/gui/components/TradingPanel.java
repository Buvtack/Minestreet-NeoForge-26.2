package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModButtonBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModTextBoxBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModButton;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.gui.components.ModTextBox;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.client.gui.MinestreetColors;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class TradingPanel extends ModPanel {

    private ModButton buy;
    private ModButton sell;
    private ModButton selectedAction;

    private ModButton abs;
    private ModButton percentage;
    private ModButton selectedAmountType;

    private ModButton closePosition;
    private ModTextBox amount;

    private ModButton send;

    private ItemStack selectedItem;

    public TradingPanel(int x, int y, int width, int height) {
        super(x, y, width, height);

        addModWidgets(List.of(
                () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 - 35, 5, 30, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.BUY);
                    builder.hover(MinestreetColors.BUY.alphaify(0.35F), 3, 1.0F);
                    builder.focused(MinestreetColors.BUY.alphaify(0.55F));
                    buy = builder.build();
                    buy.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(buy.centerX() - buy.getContentX(), buy.centerY() - buy.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("BUY"));
                                return labelBuilder.build();
                            }
                    ));
                    buy.onClick(() -> selectedAction = buy);
                    return buy;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 5, 5, 30, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.SELL);
                    builder.hover(MinestreetColors.SELL.alphaify(0.35F), 3, 1.0F);
                    builder.focused(MinestreetColors.SELL.alphaify(0.55F));
                    sell = builder.build();
                    sell.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(sell.centerX() - sell.getContentX(), sell.centerY() - sell.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("SELL"));
                                return labelBuilder.build();
                            }
                    ));
                    sell.onClick(() -> selectedAction = sell);
                    return sell;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 - 9, 45, 20, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.focused(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    abs = builder.build();
                    abs.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(abs.centerX() - abs.getContentX(), abs.centerY() - abs.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("ABS"));
                                return labelBuilder.build();
                            }
                    ));
                    abs.onClick(() -> selectedAmountType = abs);
                    return abs;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 11, 45, 20, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.focused(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    percentage = builder.build();
                    percentage.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(percentage.centerX() - percentage.getContentX(), percentage.centerY() - percentage.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("%"));
                                return labelBuilder.build();
                            }
                    ));
                    percentage.onClick(() -> selectedAmountType = percentage);
                    return percentage;
                }, () -> {
                    ModTextBoxBuilder builder = new ModTextBoxBuilder();
                    builder.bounds(5, 45, 100, 20);
                    builder.textColor(ModColors.WHITE);
                    builder.background(ModColors.BLACK);
                    builder.border(ModColors.BLACK.brighten(0.2F));
                    builder.focusedBorder(ModColors.VANILLA_AQUA);
                    amount = builder.build();
                    return amount;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 35, 45, 78, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.SELL);
                    builder.hover(MinestreetColors.SELL.alphaify(0.35F), 3, 1.0F);
                    builder.pressed(MinestreetColors.SELL.alphaify(0.6F));
                    closePosition = builder.build();
                    closePosition.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(closePosition.centerX() - closePosition.getContentX(), closePosition.centerY() - closePosition.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("Close Position"));
                                return labelBuilder.build();
                            }
                    ));
                    return closePosition;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 - 50, height - 25, 100, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.pressed(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    send = builder.build();
                    send.addModWidgets(List.of(
                            () -> {
                                ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                labelBuilder.alignment(Alignment.CENTER);
                                labelBuilder.coords(send.centerX() - send.getContentX(), send.centerY() - send.getContentY() - ClientModHelper.font().lineHeight / 2);
                                labelBuilder.textColor(ModColors.WHITE);
                                labelBuilder.content(Component.literal("Send Order"));
                                return labelBuilder.build();
                            }
                    ));
                    return send;
                }
        ));
    }
}

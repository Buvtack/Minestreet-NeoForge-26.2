package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskNames;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModButtonBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModTextBoxBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModButton;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.gui.components.ModTextBox;
import com.buvtack.buvtackscore.client.gui.components.ModWidget;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.buvtack.buvtackscore.common.util.CommonModHelper;
import com.google.gson.JsonObject;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.StockMarketKeys;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.client.Logos;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.Positions;
import com.yuval.minestreet.client.TranslationKeys;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.client.gui.screens.TradingStationScreen;
import com.yuval.minestreet.common.Order;
import com.yuval.minestreet.common.Position;
import com.yuval.minestreet.network.packets.SendOrderPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.time.Instant;
import java.util.List;

public class TradingPanel extends ModPanel implements Refreshable {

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

        renderTasks.removeTask(DefaultTaskNames.renderModWidgets);
        renderTasks.removeTask(DefaultTaskNames.tickModWidgets);
        renderTasks.removeTask(DefaultTaskNames.renderVanillaWidgets);

        renderTasks.addTask(DefaultTaskNames.renderModWidgets, new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            TradingStationScreen screen = MinestreetHelper.tradingScreen();
            if (screen.getSelectedEntry() != null) {
                for (ModWidget widget : modWidgets)
                    widget.render(graphics, mouseX, mouseY, partialTick);
            }
        }));

        tickTasks.addTask(DefaultTaskNames.tickModWidgets, new ModTask<>(() -> {
            TradingStationScreen screen = MinestreetHelper.tradingScreen();
            if (screen.getSelectedEntry() != null) {
                for (ModWidget widget : modWidgets)
                    widget.tick();
            }
        }));

        renderTasks.addTask(DefaultTaskNames.renderVanillaWidgets, new ModTask<>((graphics, mouseX, mouseY, partialTick) -> {
            TradingStationScreen screen = MinestreetHelper.tradingScreen();
            if (screen.getSelectedEntry() != null)
                for (AbstractWidget widget : vanillaWidgets)
                    widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }));

        addModWidgets(List.of(
                () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 - 35, 20, 30, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.BUY);
                    builder.hover(MinestreetColors.BUY.alphaify(0.35F), 3, 1.0F);
                    builder.focused(MinestreetColors.BUY.alphaify(0.55F));
                    builder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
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
                    buy.onClick(() -> {
                        selectedAction = buy;
                        buy.setFocused(true);
                        sell.setFocused(false);
                    });
                    return buy;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 5, 20, 30, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.SELL);
                    builder.hover(MinestreetColors.SELL.alphaify(0.35F), 3, 1.0F);
                    builder.focused(MinestreetColors.SELL.alphaify(0.55F));
                    builder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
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
                    sell.onClick(() -> {
                        selectedAction = sell;
                        sell.setFocused(true);
                        buy.setFocused(false);
                    });
                    return sell;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 - 9, 45, 20, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.focused(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    builder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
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
                    abs.onClick(() -> {
                        selectedAmountType = abs;
                        abs.setFocused(true);
                        percentage.setFocused(false);
                    });
                    return abs;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 11, 45, 20, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.focused(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    builder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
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
                    percentage.onClick(() -> {
                        selectedAmountType = percentage;
                        percentage.setFocused(true);
                        abs.setFocused(false);
                    });
                    return percentage;
                }, () -> {
                    ModTextBoxBuilder builder = new ModTextBoxBuilder();
                    builder.bounds(5, 45, 100, 20);
                    builder.textColor(ModColors.WHITE);
                    builder.background(ModColors.BLACK);
                    builder.border(ModColors.BLACK.brighten(0.2F));
                    builder.focusedBorder(ModColors.VANILLA_AQUA);
                    amount = builder.build();
                    amount.renderTasks.addTask("placeholder", new ModTask<>(DefaultTaskPriorities.CONTENT + 1, (graphics, mouseX, mouseY, partialTick) -> {
                        if (amount.getText().isEmpty())
                            graphics.text(ClientModHelper.font(), "Amount:", amount.x + 5, amount.centerY() - ClientModHelper.font().lineHeight / 2, MinestreetColors.WHITE.transparensify(0.4F).color);
                    }));
                    return amount;
                }, () -> {
                    ModButtonBuilder builder = new ModButtonBuilder();
                    builder.bounds(width / 2 + 35, 45, 78, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.SELL);
                    builder.hover(MinestreetColors.SELL.alphaify(0.35F), 3, 1.0F);
                    builder.pressed(MinestreetColors.SELL.alphaify(0.6F));
                    closePosition = builder.build();
                    closePosition.onClick(this::closePosition);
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
                    builder.bounds(width / 2 - 50, height - 40, 100, 20);
                    builder.withVanillaBackground();
                    builder.background(MinestreetColors.NEUTRAL);
                    builder.hover(MinestreetColors.NEUTRAL.alphaify(0.3F), 3, 1.0F);
                    builder.pressed(MinestreetColors.NEUTRAL.alphaify(0.6F));
                    send = builder.build();
                    send.onClick(this::sendOrder);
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

        renderTasks.addTask("renderSelectedItem", new ModTask<>(DefaultTaskPriorities.CONTENT, this::renderItem));
        renderTasks.addTask("renderStockInfo", new ModTask<>(DefaultTaskPriorities.CONTENT, this::renderStockInfo));
        renderTasks.addTask("renderBackground", new ModTask<>(DefaultTaskPriorities.BACKGROUND, (graphics, mouseX, mouseY, partialTick) -> graphics.fill(left(), top(), right(), bottom(), MinestreetColors.STOCK_LIST_COLOR.transparensify(0.25F).color)));
    }

    private void renderItem(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (selectedItem != null && !selectedItem.isEmpty()) {
            Component text = Component.translatable(TranslationKeys.TRADING_PANEL_SELECTED_ITEM).append(": ").append(Component.literal(selectedItem.getHoverName().getString()).withStyle(ChatFormatting.BOLD));
            int textWidth = ClientModHelper.font().width(text);
            graphics.text(ClientModHelper.font(), text, contentLeft() + 5, contentBottom() - 5 - ClientModHelper.font().lineHeight, MinestreetColors.WHITE.color);
            graphics.item(selectedItem, contentLeft() + 5 + textWidth, contentBottom() - 5 - ClientModHelper.font().lineHeight - 4);
            graphics.text(ClientModHelper.font(), "x" + MinestreetHelper.getItemCount(selectedItem), contentLeft() + 21 + textWidth, contentBottom() - ClientModHelper.font().lineHeight, MinestreetColors.VANILLA_GOLD.color);
        }
    }

    private void renderStockInfo(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        TradingStationScreen screen = MinestreetHelper.tradingScreen();
        if (screen.getSelectedEntry() != null) {
            String ticker = screen.getSelectedEntry().getTicker();
            JsonObject stock = StockMarket.get(ticker);
            graphics.blit(Logos.logo(ticker), contentLeft() + 5, contentTop() + 5, contentLeft() + 21, contentTop() + 21, 0, 1, 0, 1);
            graphics.text(ClientModHelper.font(), StockMarket.shortName(stock), centerX() - ClientModHelper.font().width(StockMarket.shortName(stock)) / 2, contentTop() + 5, MinestreetColors.WHITE.color);

            graphics.text(ClientModHelper.font(), "Price: " + StockMarket.price(stock), contentLeft() + 5, contentBottom() - 90, ModColors.WHITE.color);

            int textX = contentLeft() + 5;
            int textY = contentBottom() - 90 + ClientModHelper.font().lineHeight + 2;
            graphics.text(ClientModHelper.font(), "Change: ", textX, textY, ModColors.WHITE.color);
            textX += ClientModHelper.font().width("Change: ");
            graphics.text(ClientModHelper.font(), MinestreetHelper.format(StockMarket.change(stock)), textX, textY, MinestreetHelper.getColor(StockMarket.change(stock)).color);
            textX += ClientModHelper.font().width(MinestreetHelper.format(StockMarket.change(stock)));
            graphics.text(ClientModHelper.font(), " | ", textX, textY, ModColors.WHITE.color);
            textX += ClientModHelper.font().width(" | ");
            graphics.text(ClientModHelper.font(), MinestreetHelper.format(StockMarket.changePercentage(stock)) + "%", textX, textY, MinestreetHelper.getColor(StockMarket.change(stock)).color);

            textX = contentLeft() + 5;
            textY = contentBottom() - 90 + 2 * (ClientModHelper.font().lineHeight + 2);
            graphics.text(ClientModHelper.font(), "Volume: " + MinestreetHelper.format(stock.get(StockMarketKeys.VOLUME).getAsLong()), textX, textY, ModColors.WHITE.color);

            textY += ClientModHelper.font().lineHeight + 2;
            graphics.text(ClientModHelper.font(), "Asset Type: " + stock.get(StockMarketKeys.ASSET_TYPE).getAsString(), textX, textY, ModColors.WHITE.color);

            if (screen.getSelectedEntry() instanceof PositionEntry entry) {
                Position position = entry.getPosition();
                textX = centerX();
                textY = contentBottom() - 90;
                graphics.text(ClientModHelper.font(), "Value: " + MinestreetHelper.format(position.worth()), textX, textY, ModColors.WHITE.color);
                textY += ClientModHelper.font().lineHeight + 2;
                graphics.text(ClientModHelper.font(), "Entry Price: " + MinestreetHelper.format(position.getPrice()), textX, textY, ModColors.WHITE.color);
                textY += ClientModHelper.font().lineHeight + 2;

                graphics.text(ClientModHelper.font(), Component.literal("PnL: "), textX, textY, ModColors.WHITE.color);
                textX += ClientModHelper.font().width("PnL: ");
                graphics.text(ClientModHelper.font(), Component.literal(MinestreetHelper.format(position.pnl())), textX, textY, MinestreetHelper.getColor(position.pnl()).color);
                textX += ClientModHelper.font().width(MinestreetHelper.format(position.pnl()));
                graphics.text(ClientModHelper.font(), Component.literal(" | "), textX, textY, ModColors.WHITE.color);
                textX += ClientModHelper.font().width(" | ");
                graphics.text(ClientModHelper.font(), Component.literal(MinestreetHelper.format(position.pnlPercentage()) + "%"), textX, textY, MinestreetHelper.getColor(position.pnlPercentage()).color);
//                textY += ClientModHelper.font().lineHeight + 2;
//                graphics.text(ClientModHelper.font(), Component.literal("PnL%: ").append(Component.literal(position.pnlPercentage() + "%").withColor(position.pnl() > 0 ? TextColor.GREEN : (position.pnl() == 0 ? TextColor.WHITE : TextColor.RED))), textX, textY, ModColors.WHITE.color);
            }
        }
    }

    @Override
    public boolean focused() {
        return super.focused() || amount.focused();
    }

    @Override
    public void refresh() {
        TradingStationScreen screen = MinestreetHelper.tradingScreen();
        selectedItem = screen.getSelectedStack();
    }

    public void sendOrder() {
        TradingStationScreen screen = MinestreetHelper.tradingScreen();
        if (screen.getSelectedEntry() == null)
            return;
        if (selectedAction == null || selectedAmountType == null || selectedItem == null)
            return;
        if (selectedAction == sell && !(screen.getSelectedEntry() instanceof PositionEntry))
            return;

        JsonObject stock = StockMarket.get(screen.getSelectedEntry().getTicker());
        double amount = selectedAmountType == abs ? Double.parseDouble(this.amount.getText()) : getAmountPercentage();

        Order order = new Order(
                StockMarket.ticker(stock),
                BuiltInRegistries.ITEM.getKey(selectedItem.getItem()),
                amount,
                StockMarket.price(stock),
                ClientModHelper.player().getUUID(),
                selectedAction == buy ? Order.Type.BUY : Order.Type.SELL
                );

        ClientPacketDistributor.sendToServer(new SendOrderPacket(order.toJsonString()));
    }

    private double getAmountPercentage() {
        TradingStationScreen screen = MinestreetHelper.tradingScreen();
        return selectedAction == buy
                ? CommonModHelper.getItemCount(ClientModHelper.player(), selectedItem.getItem()) * Double.parseDouble(amount.getText()) / 100
                : ((PositionEntry) screen.getSelectedEntry()).getPosition().worth() * Double.parseDouble(amount.getText()) / 100;
    }

    public void closePosition() {
        if (!MinestreetHelper.isTradingStation())
            return;

        TradingStationScreen screen = MinestreetHelper.tradingScreen();
        if (!(screen.getSelectedEntry() instanceof PositionEntry))
            return;

        Position position = ((PositionEntry) screen.getSelectedEntry()).getPosition();
        Order order = new Order(
                position.getTicker(),
                position.getItem(),
                position.worth(),
                position.getPrice(),
                position.getOwnerUUID(),
                Order.Type.SELL
        );
        ClientPacketDistributor.sendToServer(new SendOrderPacket(order.toJsonString()));
    }
}

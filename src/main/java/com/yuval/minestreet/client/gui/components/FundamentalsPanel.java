package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModPanelBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.google.gson.JsonObject;
import com.yuval.minestreet.PastPerformance;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.StockMarketKeys;
import com.yuval.minestreet.client.Logos;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.client.gui.screens.TradingStationScreen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FundamentalsPanel extends ModPanel implements Refreshable {

    private String ticker;
    private JsonObject stock;

    private PastPerformanceSection pastPerf;

    public FundamentalsPanel(int x, int y, int width, int height) {
        super(x, y, width, height);

        if (MinestreetHelper.tradingScreen().getSelectedEntry() != null)
            init();

        tickTasks.addTask("tick", new ModTask<>(() -> {
//            TradingStationScreen screen = MinestreetHelper.tradingScreen();
//            if (screen.getSelectedEntry() != null) {
//                ticker = screen.getSelectedEntry().getTicker();
//                stock = StockMarket.get(ticker);
//            }
            init();
        }));

        renderTasks.addTask("renderPastPerformanceTitle", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            if (pastPerf == null)
                return;

            graphics.text(ClientModHelper.font(), "Past Performance (including dividends): ", x + 5, pastPerf.y - ClientModHelper.font().lineHeight, ModColors.WHITE.color);
        }));

        renderTasks.addTask("renderInfo", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            if (stock == null)
                return;

            graphics.blit(Logos.logo(ticker), contentLeft() + 5, contentTop() + 5, contentLeft() + 21, contentTop() + 21, 0, 1, 0, 1);
            graphics.text(ClientModHelper.font(), StockMarket.shortName(stock), centerX() - ClientModHelper.font().width(StockMarket.shortName(stock)) / 2, contentTop() + 5, MinestreetColors.WHITE.color);

            graphics.text(ClientModHelper.font(), "Price: " + StockMarket.price(stock), contentLeft() + 5, contentTop() + 25, ModColors.WHITE.color);

            int textX = contentLeft() + 5;
            int textY = contentTop() + 25 + ClientModHelper.font().lineHeight + 2;
            graphics.text(ClientModHelper.font(), "Change: ", textX, textY, ModColors.WHITE.color);
            textX += ClientModHelper.font().width("Change: ");
            graphics.text(ClientModHelper.font(), MinestreetHelper.format(StockMarket.change(stock)), textX, textY, MinestreetHelper.getColor(StockMarket.change(stock)).color);
            textX += ClientModHelper.font().width(MinestreetHelper.format(StockMarket.change(stock)));
            graphics.text(ClientModHelper.font(), " | ", textX, textY, ModColors.WHITE.color);
            textX += ClientModHelper.font().width(" | ");
            graphics.text(ClientModHelper.font(), MinestreetHelper.format(StockMarket.changePercentage(stock)) + "%", textX, textY, MinestreetHelper.getColor(StockMarket.change(stock)).color);

            textX = contentLeft() + 5;
            textY = contentTop() + 25 + 2 * (ClientModHelper.font().lineHeight + 2);
            graphics.text(ClientModHelper.font(), "Volume: " + MinestreetHelper.format(stock.get(StockMarketKeys.VOLUME).getAsLong()), textX, textY, ModColors.WHITE.color);

            textY += ClientModHelper.font().lineHeight + 2;
            graphics.text(ClientModHelper.font(), "Asset Type: " + stock.get(StockMarketKeys.ASSET_TYPE).getAsString(), textX, textY, ModColors.WHITE.color);

            if (getMarketCapOrAUM() != null) {
                textY += ClientModHelper.font().lineHeight + 2;
                graphics.text(ClientModHelper.font(), getMarketCapOrAUM() + MinestreetHelper.format(getMarketCapOrAUMValue()), textX, textY, ModColors.WHITE.color);
            }

            textX = contentLeft() + getContentWidth() / 2 + 4;
            textY = contentTop() + 25 + ClientModHelper.font().lineHeight + 2;

            if (stock.has(StockMarketKeys.FIFTY_TWO_WEEK_HIGH)) {
                graphics.text(ClientModHelper.font(), "52 Week High: " + MinestreetHelper.format(StockMarket.fiftyTwoWeekHigh(stock)), textX, textY, ModColors.WHITE.color);
                textY += ClientModHelper.font().lineHeight + 2;
            }
            if (stock.has(StockMarketKeys.FIFTY_TWO_WEEK_LOW)) {
                graphics.text(ClientModHelper.font(), "52 Week Low: " + MinestreetHelper.format(StockMarket.fiftyTwoWeekLow(stock)), textX, textY, ModColors.WHITE.color);
                textY += ClientModHelper.font().lineHeight + 2;
            }
            if (stock.has(StockMarketKeys.PE_RATIO)) {
                graphics.text(ClientModHelper.font(), "P/E Ratio: " + MinestreetHelper.format(StockMarket.peRatio(stock)), textX, textY, ModColors.WHITE.color);
                textY += ClientModHelper.font().lineHeight + 2;
            }
            if (stock.has(StockMarketKeys.DIVIDEND_YIELD)) {
                graphics.text(ClientModHelper.font(), "Div Yield: " + MinestreetHelper.format(StockMarket.dividendYield(stock)) + "%", textX, textY, ModColors.WHITE.color);
            }
        }));
    }

    private void init() {
        if (MinestreetHelper.tradingScreen().getSelectedEntry() == null)
            return;

        ticker = MinestreetHelper.tradingScreen().getSelectedEntry().getTicker();
        stock = StockMarket.get(ticker);
        pastPerf = new PastPerformanceSection(width / 2 - 80, y / 2 + 90);

        modWidgets.clear();
        addModWidgets(List.of(
                () -> pastPerf
        ));
    }

    private String getMarketCapOrAUM() {
        return stock.get(StockMarketKeys.AUM) != null ? "AUM: " : (stock.get(StockMarketKeys.MARKET_CAP) != null ? "Market Cap: " : null);
    }

    private double getMarketCapOrAUMValue() {
        if (getMarketCapOrAUM() == null)
            return 0;

        return getMarketCapOrAUM().equalsIgnoreCase("aum: ") ? StockMarket.aum(stock) : StockMarket.marketCap(stock);
    }

    @Override
    public void refresh() {
        init();
    }

    private static class PastPerformanceSection extends ModPanel implements Refreshable {

        private static int width = 160;
        private static int height = 70;

        private int gap = 5;
        private int perfWidth = 50;
        private int perfHeight = 20;

        private ModPanel day;
        private ModPanel week;
        private ModPanel month;
        private ModPanel half;
        private ModPanel ytd;
        private ModPanel year;
        private ModPanel fiveYears;
        private ModPanel tenYears;
        private ModPanel allTime;

        private PastPerformance perf;
        private String ticker;
        private JsonObject stock;

        public PastPerformanceSection(int x, int y) {
            super(x, y, width, height);

            if (MinestreetHelper.tradingScreen().getSelectedEntry() == null)
                return;

            init();

            tickTasks.addTask("tick", new ModTask<>(() -> {
                ticker = MinestreetHelper.tradingScreen().getSelectedEntry().getTicker();
                stock = StockMarket.get(ticker);
                perf = PastPerformance.fromStock(stock);
            }));
        }

        private void init() {
            ticker = MinestreetHelper.tradingScreen().getSelectedEntry().getTicker();
            stock = StockMarket.get(ticker);
            perf = PastPerformance.fromStock(stock);

            modWidgets.clear();
            addModWidgets(List.of(
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(0, 0, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.day()).transparensify(0.75F));
                        day = builder.build();
                        day.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(day, titleBuilder, "1 Day");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(day, labelBuilder, perf.day());
                                    return labelBuilder.build();
                                }
                        ));
                        return day;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth + gap, 0, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.week()).transparensify(0.75F));
                        week = builder.build();
                        week.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(week, titleBuilder, "1 Week");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(week, labelBuilder, perf.week());
                                    return labelBuilder.build();
                                }
                        ));
                        return week;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth * 2 + gap * 2, 0, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.month()).transparensify(0.75F));
                        month = builder.build();
                        month.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(month, titleBuilder, "1 Month");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(month, labelBuilder, perf.month());
                                    return labelBuilder.build();
                                }
                        ));
                        return month;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(0, perfHeight + gap, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.half()).transparensify(0.75F));
                        half = builder.build();
                        half.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(half, titleBuilder, "6 Months");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(half, labelBuilder, perf.half());
                                    return labelBuilder.build();
                                }
                        ));
                        return half;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth + gap, perfHeight + gap, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.ytd()).transparensify(0.75F));
                        ytd = builder.build();
                        ytd.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(ytd, titleBuilder, "YTD");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(ytd, labelBuilder, perf.ytd());
                                    return labelBuilder.build();
                                }
                        ));
                        return ytd;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth * 2 + gap * 2, perfHeight + gap, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.year()).transparensify(0.75F));
                        year = builder.build();
                        year.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(year, titleBuilder, "1 Year");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(year, labelBuilder, perf.year());
                                    return labelBuilder.build();
                                }
                        ));
                        return year;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(0, perfHeight * 2 + gap * 2, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.fiveYears()).transparensify(0.75F));
                        fiveYears = builder.build();
                        fiveYears.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(fiveYears, titleBuilder, "5 Years");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(fiveYears, labelBuilder, perf.fiveYears());
                                    return labelBuilder.build();
                                }
                        ));
                        return fiveYears;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth + gap, perfHeight * 2 + gap * 2, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.tenYears()).transparensify(0.75F));
                        tenYears = builder.build();
                        tenYears.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(tenYears, titleBuilder, "10 Years");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(tenYears, labelBuilder, perf.tenYears());
                                    return labelBuilder.build();
                                }
                        ));
                        return tenYears;
                    },
                    () -> {
                        ModPanelBuilder builder = new ModPanelBuilder();
                        builder.bounds(perfWidth * 2 + gap * 2, perfHeight * 2 + gap * 2, perfWidth, perfHeight);
                        builder.background(MinestreetHelper.getColor(perf.allTime()).transparensify(0.75F));
                        allTime = builder.build();
                        allTime.addModWidgets(List.of(
                                () -> {
                                  ModLabelBuilder titleBuilder = new ModLabelBuilder();
                                  applyMiniTitleSettings(allTime, titleBuilder, "All Time");
                                  return titleBuilder.build();
                                },
                                () -> {
                                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                                    applyValueSettings(allTime, labelBuilder, perf.allTime());
                                    return labelBuilder.build();
                                }
                        ));
                        return allTime;
                    }
            ));
        }

        private void applyMiniTitleSettings(ModPanel parent, ModLabelBuilder builder, String content) {
            builder.alignment(Alignment.CENTER);
            builder.coords(parent.getMarginedWidth() / 2, ClientModHelper.font().lineHeight / 4);
            builder.content(Component.literal(content));
            builder.textColor(ModColors.WHITE);
        }

        private void applyValueSettings(ModPanel parent, ModLabelBuilder builder, Double value) {
            builder.alignment(Alignment.CENTER);
            builder.coords(parent.getMarginedWidth() / 2, (int) (parent.getMarginedHeight() / 2));
            builder.content(Component.literal(MinestreetHelper.format(value) + "%"));
            builder.textColor(MinestreetHelper.getColor(value));
        }

        @Override
        public void refresh() {
            if (MinestreetHelper.tradingScreen().getSelectedEntry() != null)
                init();
        }
    }
}

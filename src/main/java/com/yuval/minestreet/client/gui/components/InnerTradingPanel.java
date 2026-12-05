package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModButtonBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModIconBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModButton;
import com.buvtack.buvtackscore.client.gui.components.ModPanel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.WolfOfMinestreet;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InnerTradingPanel extends ModPanel implements Refreshable {

    public static final int WIDTH = 228;
    public static final int HEIGHT = 168;

    private ModButton selectedTab;

    private ModButton tradingTab;
    private ModButton dividendTab;
    private ModButton fundamentalsTab;

    private TradingPanel tradingPanel;
    private ModPanel dividendPanel;
    private ModPanel fundamentalsPanel;

    private Map<ModButton, ModPanel> buttonToPanelMap;

    public InnerTradingPanel(int x, int y) {
        super(x, y, WIDTH, HEIGHT);
        buttonToPanelMap = new HashMap<>();

        tradingPanel = new TradingPanel(x, y, WIDTH, HEIGHT);
        dividendPanel = new DividendPanel(x, y, WIDTH, HEIGHT);
        fundamentalsPanel = new FundamentalsPanel(x, y, WIDTH, HEIGHT);

        ModButtonBuilder tradingTabBuilder = new ModButtonBuilder();
        tradingTabBuilder.bounds(-x + 5, -y + ClientModHelper.screen().height - 25, 20, 20);
        tradingTabBuilder.withVanillaBackground();
        tradingTabBuilder.hover(ModColors.WHITE.transparensify(0.72F), 3, 1.0F);
        tradingTabBuilder.focused(ModColors.WHITE.transparensify(0.6F));
        tradingTabBuilder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
        tradingTab = tradingTabBuilder.build();
        tradingTab.addModWidgets(List.of(
                () -> {
                    ModIconBuilder builder = new ModIconBuilder();
                    builder.icon(Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "textures/gui/icons/trading_tab_icon.png"));
                    builder.bounds(2, 2, 16, 16);
                    return builder.build();
                }
        ));
        tradingTab.onClick(() -> selectedTab = tradingTab);

        ModButtonBuilder dividendTabBuilder = new ModButtonBuilder();
        dividendTabBuilder.bounds(-x + 27, -y + ClientModHelper.screen().height - 25, 20, 20);
        dividendTabBuilder.withVanillaBackground();
        dividendTabBuilder.hover(ModColors.WHITE.transparensify(0.72F), 3, 1.0F);
        dividendTabBuilder.focused(ModColors.WHITE.transparensify(0.6F));
        dividendTabBuilder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
        dividendTab = dividendTabBuilder.build();
        dividendTab.addModWidgets(List.of(
                () -> {
                    ModIconBuilder builder = new ModIconBuilder();
                    builder.icon(Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "textures/gui/icons/dividend_tab_icon.png"));
                    builder.bounds(2, 2, 16, 16);
                    return builder.build();
                }
        ));
        dividendTab.onClick(() -> selectedTab = dividendTab);

        ModButtonBuilder fundamentalsTabBuilder = new ModButtonBuilder();
        fundamentalsTabBuilder.bounds(-x + 49, -y + ClientModHelper.screen().height - 25, 20, 20);
        fundamentalsTabBuilder.withVanillaBackground();
        fundamentalsTabBuilder.hover(ModColors.WHITE.transparensify(0.72F), 3, 1.0F);
        fundamentalsTabBuilder.focused(ModColors.WHITE.transparensify(0.6F));
        fundamentalsTabBuilder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
        fundamentalsTab = fundamentalsTabBuilder.build();
        fundamentalsTab.addModWidgets(List.of(
                () -> {
                    ModIconBuilder builder = new ModIconBuilder();
                    builder.icon(Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "textures/gui/icons/info.png"));
                    builder.bounds(2, 2, 16, 16);
                    return builder.build();
                }
        ));
        fundamentalsTab.onClick(() -> selectedTab = fundamentalsTab);

        selectedTab = tradingTab;
        addModWidgets(List.of(() -> tradingTab, () -> dividendTab, () -> fundamentalsTab));

        buttonToPanelMap.put(tradingTab, tradingPanel);
        buttonToPanelMap.put(dividendTab, dividendPanel);
        buttonToPanelMap.put(fundamentalsTab, fundamentalsPanel);

        tickTasks.addTask("tickPanels", new ModTask<>(this::tickPanels));
        renderTasks.addTask("renderTasks", new ModTask<>(this::renderPanels));
    }

    private void tickPanels() {
        if (buttonToPanelMap.get(selectedTab) != null)
            buttonToPanelMap.get(selectedTab).tick();
    }

    private void renderPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (buttonToPanelMap.get(selectedTab) != null)
            buttonToPanelMap.get(selectedTab).render(graphics, mouseX, mouseY, partialTick);

        tradingTab.setFocused(false);
        dividendTab.setFocused(false);
        fundamentalsTab.setFocused(false);
        selectedTab.setFocused(true);
    }

    @Override
    public boolean focused() {
        return super.focused() || tradingPanel.focused() || dividendPanel.focused() || fundamentalsPanel.focused();
    }

    public void refresh() {
//        fundamentalsPanel = new FundamentalsPanel(x, y, WIDTH, HEIGHT);
//        ((Refreshable) buttonToPanelMap.get(selectedTab)).refresh();
        for (ModPanel panel : buttonToPanelMap.values())
            ((Refreshable) panel).refresh();
    }
}

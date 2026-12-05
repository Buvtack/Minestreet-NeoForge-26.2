package com.yuval.minestreet.client.gui.screens;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModEntryListBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModScrollBarBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModTextBoxBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModEntryList;
import com.buvtack.buvtackscore.client.gui.components.ModTextBox;
import com.buvtack.buvtackscore.client.gui.components.ModWidget;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.buvtack.buvtackscore.client.util.ModKeyboardHandler;
import com.google.gson.JsonObject;
import com.yuval.minestreet.CommonModHelper;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.Positions;
import com.yuval.minestreet.client.StockMarketClient;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.client.gui.components.InnerTradingPanel;
import com.yuval.minestreet.client.gui.components.MinestreetEntry;
import com.yuval.minestreet.client.gui.components.PositionEntry;
import com.yuval.minestreet.client.gui.components.StockEntry;
import com.yuval.minestreet.common.Order;
import com.yuval.minestreet.common.Position;
import com.yuval.minestreet.network.packets.SearchStockPacket;
import com.yuval.minestreet.network.packets.SendOrderPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.*;
import java.util.function.Supplier;

public class TradingStationScreen extends ModScreen<TradingStationMenu> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "textures/gui/container/trading_station.png");

    private Inventory inventory;
    private byte inventoryRefreshTicks = 2;
    private byte inventoryRefreshTicksRemaining = 2;

    private ModSlot[][] inventorySlots;
    private ModSlot[] hotbarSlots;
    private ModSlot selectedSlot;
    private ItemStack selectedStack;

    private List<ModWidget> modWidgets;

    private byte typeWindow = 20;
    private String lastSearched = "";

    private ModTextBox searchStock;
    private ModTextBox searchPosition;

    private ModEntryList<StockEntry> stocks;
    private ModEntryList<PositionEntry> positions;
    private MinestreetEntry selectedEntry;

    private InnerTradingPanel innerTradingPanel;

    public TradingStationScreen(TradingStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.inventory = inventory;
        inventorySlots = new ModSlot[3][9];
        hotbarSlots = new ModSlot[9];
        modWidgets = new ArrayList<>();
    }

    @Override
    public void init() {
        super.init();
        innerTradingPanel = new InnerTradingPanel(width / 2 - InnerTradingPanel.WIDTH / 2 + 1, height / 2 - InnerTradingPanel.HEIGHT / 2 - 39);
        modWidgets.clear();

        initInventory();

        ModTextBoxBuilder searchStockBuilder = new ModTextBoxBuilder();
        searchStockBuilder.bounds(5, 5, 110, 25);
        searchStockBuilder.textColor(MinestreetColors.WHITE);
        searchStockBuilder.background(ModColors.BLACK);
        searchStockBuilder.focused(ModColors.BLACK);
        searchStockBuilder.border(ModColors.BLACK.brighten(0.5F));
        searchStockBuilder.focusedBorder(ModColors.VANILLA_AQUA);
        searchStock = searchStockBuilder.build();
        searchStock.renderTasks.addTask("renderPlaceholder", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            if (searchStock.getText().isEmpty())
                graphics.text(ClientModHelper.font(), "Search Asset...", searchStock.getContentX() + 6, searchStock.centerY() - ClientModHelper.font().lineHeight / 2, ModColors.BLACK.brighten(0.5F).color);
        }));
        searchStock.tickTasks.addTask("refreshInnerTradingPanel", new ModTask<>(() -> {
            if (searchStock.pressed() && innerTradingPanel != null)
                innerTradingPanel.refresh();
        }));

        ModTextBoxBuilder searchPositionBuilder = new ModTextBoxBuilder();
        searchPositionBuilder.bounds(width - 115, 5, 110, 25);
        searchPositionBuilder.textColor(MinestreetColors.WHITE);
        searchPositionBuilder.background(ModColors.BLACK);
        searchPositionBuilder.focused(ModColors.BLACK);
        searchPositionBuilder.border(ModColors.BLACK.brighten(0.5F));
        searchPositionBuilder.focusedBorder(ModColors.VANILLA_AQUA);
        searchPosition = searchPositionBuilder.build();
        searchPosition.renderTasks.addTask("renderPlaceholder", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            if (searchPosition.getText().isEmpty())
                graphics.text(ClientModHelper.font(), "Search Position...", searchPosition.getContentX() + 6, searchPosition.centerY() - ClientModHelper.font().lineHeight / 2, ModColors.BLACK.brighten(0.5F).color);
        }));
        searchPosition.tickTasks.addTask("refreshInnerTradingPanel", new ModTask<>(() -> {
            if (searchPosition.pressed() && innerTradingPanel != null)
                innerTradingPanel.refresh();
        }));

        initStocks();
        populateStocks();
        initPositions();
        populatePositions();
        modWidgets.addAll(List.of(searchStock, searchPosition, stocks, positions, innerTradingPanel));
    }

    private void initStocks() {
        ModEntryListBuilder<StockEntry> stocksBuilder = new ModEntryListBuilder<>();
        stocksBuilder.bounds(1, 40, 130, 180);
        stocksBuilder.gap(3);
        stocksBuilder.focusEntryOnClick(true);

        ModScrollBarBuilder bar = new ModScrollBarBuilder();
        bar.bounds(0, 0, 5, 0);
        bar.pivot(ModColors.BLACK.brighten(0.7F), ModColors.VANILLA_AQUA.desaturate(0.75F), 3, 1.0F, ModColors.VANILLA_AQUA.desaturate(0.5F));
        bar.background(ModColors.TRANSPARENT);
        stocksBuilder.bar(bar.build(), Alignment.LEFT);
        stocksBuilder.entries(List.of());

        stocks = stocksBuilder.build();
    }

    private void populateStocks() {
        for (JsonObject stock : StockMarket.storedStocks.values()) {
            StockEntry entry = new StockEntry(0, 0, stock);
            stocks.addEntries(List.of(() -> entry));
        }
    }

    private void initPositions() {
        ModEntryListBuilder<PositionEntry> positionsBuilder = new ModEntryListBuilder<>();
        positionsBuilder.bounds(width - 131, 40, 130, 180);
        positionsBuilder.gap(3);
        positionsBuilder.focusEntryOnClick(true);

        ModScrollBarBuilder bar = new ModScrollBarBuilder();
        bar.bounds(0, 0, 5, 0);
        bar.pivot(ModColors.BLACK.brighten(0.7F), ModColors.VANILLA_AQUA.desaturate(0.75F), 3, 1.0F, ModColors.VANILLA_AQUA.desaturate(0.5F));
        bar.background(ModColors.TRANSPARENT);
        positionsBuilder.bar(bar.build(), Alignment.RIGHT);
        positionsBuilder.entries(List.of());

        positions = positionsBuilder.build();
    }

    private void populatePositions() {
        for (Position position : Positions.positions.values()) {
            PositionEntry entry = new PositionEntry(0, 0, position);
            positions.addEntries(List.of(() -> entry));
        }
    }

    private void initInventory() {
        final int startX = width / 2 - 79;
        final int startY = height / 2 + 52;

        int x = startX;
        int y = startY;

        int slotWidth = 18, slotHeight = 18;

        for (int row = 0; row < 3; row++) {
            x = startX;
            for (int col = 0; col < 9; col++) {
                int slot = col + row * 9 + 9;
                ItemStack stack = inventory.getItem(slot);
                inventorySlots[row][col] = new ModSlot(slot, x, y, slotWidth, slotHeight, stack);
                x += slotWidth;
            }
            y += slotHeight;
        }

        y += 4;
        x = startX;
        for (int col = 0; col < 9; col++) {
            ItemStack stack = inventory.getItem(col);
            hotbarSlots[col] = new ModSlot(col, x, y, slotWidth, slotHeight, stack);
            x += slotWidth;
        }
    }

    public void refreshInventory() {
        inventoryRefreshTicksRemaining = inventoryRefreshTicks;
    }

    public void updateInventory() {
        inventory = Minecraft.getInstance().player.getInventory();
        initInventory();
    }

    @Override
    public void containerTick() {
        if (inventoryRefreshTicksRemaining > 0) {
            updateInventory();
            inventoryRefreshTicksRemaining--;
        }

        for (ModWidget widget : modWidgets)
            widget.tick();

        typeWindow--;
        String searched = searchStock.getText();
        if (!searched.equalsIgnoreCase(lastSearched) && typeWindow <= 0) {
            if (!searched.isBlank())
                ClientPacketDistributor.sendToServer(new SearchStockPacket(searched));
            else
                updateStockEntryList();

            lastSearched = new String(searched);
        }


        ClientModHelper.resetInputChar();
        ClientModHelper.resetKeyPressed();
    }

    public void updateStockEntryList() {
        modWidgets.remove(stocks);
        initStocks();

        Iterable<String> tickers = searchStock.getText().isBlank() ? Arrays.asList(StockMarket.INITIAL_TICKERS) : StockMarket.storedStocks.keySet();
        String searched = searchStock.getText().toUpperCase();
        for (String ticker : tickers) {
            JsonObject stock = StockMarket.get(ticker);
            String stockName = StockMarket.name(stock).toUpperCase();
            if (ticker.contains(searched) || stockName.contains(searched)) {
                StockEntry entry = new StockEntry(0, 0, stock);
                stocks.addEntries(List.of(() -> entry));
            }
        }
        modWidgets.add(stocks);
    }

    public void updatePositionEntryList() {
        modWidgets.remove(positions);
        initPositions();

        for (Position position : Positions.positions.values()) {
            PositionEntry entry = new PositionEntry(0, 0, position);
            positions.addEntries(List.of(() -> entry));
        }
        modWidgets.add(positions);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        this.graphics = graphics;

        int x = width / 2 - 192;
        int y = height / 2 - 144;
        graphics.blit(TEXTURE, x, y, x + 384, y + 288, 0, 1, 0, 1);
        renderSlots(graphics, mouseX, mouseY);

        for (ModWidget widget : modWidgets)
            widget.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        for (int row = 0; row < inventorySlots.length; row++)
            for (int col = 0; col < inventorySlots[0].length; col++) {
                ModSlot slot = inventorySlots[row][col];
                if (slot != null)
                    slot.render(graphics, mouseX, mouseY);
            }

        for (int col = 0; col < 9; col++) {
            ModSlot slot = hotbarSlots[col];
            if (slot != null)
                slot.render(graphics, mouseX, mouseY);
        }
    }

    public void refresh() {
        innerTradingPanel.refresh();
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int buttonNum, ContainerInput containerInput) {}
    @Override
    protected boolean isHovering(int left, int top, int w, int h, double xm, double ym) { return false; }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (searchStock.focused() || searchPosition.focused() || innerTradingPanel.focused()) {
            if (Minecraft.getInstance().options.keyInventory.matches(event))
                return true;
            else if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                searchStock.setFocused(false);
                innerTradingPanel.setFocused(false);
                searchPosition.setFocused(false);
                return true;
            }
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        typeWindow = (byte) (searchStock.getText().isBlank() ? 0 : 20);
        return super.charTyped(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        setFocused(null);

        int mouseX = (int) event.x();
        int mouseY = (int) event.y();
        ItemStack prevSelectedStack = selectedStack;

        for (int i = 0; i < inventorySlots.length; i++) {
            for (int j = 0; j < inventorySlots[0].length; j++) {
                ModSlot slot = inventorySlots[i][j];
                if (slot.hovered(mouseX, mouseY) && !slot.stack.isEmpty()) {
                    selectedSlot = slot;
                    selectedStack = slot.stack;
                }
            }
        }

        for (int i = 0; i < hotbarSlots.length; i++) {
            ModSlot slot = hotbarSlots[i];
            if (slot.hovered(mouseX, mouseY) && !slot.stack.isEmpty()) {
                selectedSlot = slot;
                selectedStack = slot.stack;
            }
        }

        //if (prevSelectedStack != selectedStack)
            innerTradingPanel.refresh();

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {

        return super.hasClickedOutside(mouseX, mouseY, left, top);
    }

    public ItemStack getSelectedStack() {
        return selectedStack;
    }

    public void setSelectedStack(ItemStack selectedStack) {
        this.selectedStack = selectedStack;
    }

    public void setSelectedEntry(MinestreetEntry selectedEntry) {
        this.selectedEntry = selectedEntry;
    }

    public MinestreetEntry getSelectedEntry() {
        return selectedEntry;
    }

    private class ModSlot {

        private int x;
        private int y;
        private int width;
        private int height;
        private ItemStack stack;
        private int index;
        private int row;
        private int col;

        private static final int SELECTED_COLOR = 0x8808BB81;

        public ModSlot(int index, int x, int y, int width, int height, ItemStack stack) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.stack = stack;
        }

        public boolean hovered(int mouseX, int mouseY) {
            return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        }

        public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            if (this == selectedSlot || selectedStack != null && stack.is(selectedStack.getItem()))
                graphics.fill(x, y, x + width - 1, y + height - 1, SELECTED_COLOR);

            graphics.item(stack, x, y);
            graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y);
            if (hovered(mouseX, mouseY)) {
                graphics.fill(x, y, x + width - 1, y + height - 1, 0x55FFFFFF);

                if (!stack.is(Items.AIR))
                    graphics.setTooltipForNextFrame(
                            font,
                            getTooltipFromItem(minecraft, stack),
                            stack.getTooltipImage(),
                            mouseX, mouseY
                    );
            }
        }
    }
}

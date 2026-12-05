package com.yuval.minestreet.common;

import com.google.gson.JsonObject;
import com.yuval.minestreet.CommonModHelper;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.StockMarketKeys;
import com.yuval.minestreet.network.packets.ClaimDividendPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.io.File;
import java.nio.file.Path;

public class Dividend {

    private ItemStack item;
    private int amount;
    private Player owner;

    public Dividend(ItemStack item, int amount, Player owner) {
        this.item = item;
        this.amount = amount;
        this.owner = owner;
    }

    public int take(int amount) {
        int availableInventorySpace = CommonModHelper.getAvailableInventorySpace((ServerPlayer) owner, item.getItem());
        amount = Math.min(amount, availableInventorySpace);

        int remaining;
        if (amount > getAmount()) {
            remaining = getAmount();
            setAmount(0);
            grant(amount);
            return remaining;
        }

        remaining = getAmount() - amount;
        setAmount(remaining);
        grant(amount);
        return remaining;
    }

    public int takePercentage(double percentage) {
        int abs = (int) (getAmount() * percentage / 100d);
        return take(abs);
    }

    public void grant(int amount) {
        CommonModHelper.addItemToPlayer((ServerPlayer) owner, item.getItem(), amount);
    }

    public void save() {
        StockMarket.getOrInitPositionPath();
        Path positionsPath = StockMarket.getOrInitPathFile(owner.getUUID());
        JsonObject root = Position.getFileAsJsonObject(positionsPath);
        JsonObject dividends = root.get(StockMarketKeys.DIVIDENDS).getAsJsonObject();
        dividends.addProperty(BuiltInRegistries.ITEM.getKey(item.getItem()).toString(), amount);
        if (amount == 0)
            delete();

        StockMarket.savePositionFile(positionsPath, root);
    }

    public void delete() {
        StockMarket.getOrInitPositionPath();
        Path positionPath = StockMarket.getOrInitPathFile(owner.getUUID());
        JsonObject root = Position.getFileAsJsonObject(positionPath);
        JsonObject dividends = root.get(StockMarketKeys.DIVIDENDS).getAsJsonObject();
        dividends.remove(BuiltInRegistries.ITEM.getKey(item.getItem()).toString());
    }

    public void setItem(ItemStack item) {
        this.item = item;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public static Dividend fromPacket(ClaimDividendPacket packet, IPayloadContext context) {
        String itemId = packet.itemId();
        ItemStack item = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(itemId)));
        Player owner = context.player();
        int amount = packet.amount();
        return new Dividend(item, amount, owner);
    }
}

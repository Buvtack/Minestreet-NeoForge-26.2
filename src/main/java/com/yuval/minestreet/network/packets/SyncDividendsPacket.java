package com.yuval.minestreet.network.packets;

import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.common.Dividend;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncDividendsPacket(String dividends) implements CustomPacketPayload {

    public static final Type<SyncDividendsPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "sync_dividends")
    );

    public static final StreamCodec<FriendlyByteBuf, SyncDividendsPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(500_000), SyncDividendsPacket::dividends,
            SyncDividendsPacket::new
    );

    public static void handle(SyncDividendsPacket packet, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            JsonObject dividends = JsonParser.parseString(packet.dividends).getAsJsonObject();
            StockMarket.storedDividends.clear();
            for (String key : dividends.keySet()) {
                Player player = ClientModHelper.player();
                ItemStack item = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(key)));
                int amount = dividends.get(key).getAsInt();
                Dividend dividend = new Dividend(item, amount, player);
                StockMarket.storedDividends.add(dividend);
            }

            if (MinestreetHelper.isTradingStation()) {
                MinestreetHelper.tradingScreen().refresh();
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

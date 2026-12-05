package com.yuval.minestreet.network.packets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.yuval.minestreet.StockMarket;
import com.yuval.minestreet.StockMarketKeys;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.common.Dividend;
import com.yuval.minestreet.common.Position;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public record ClaimDividendPacket(String itemId, int amount) implements CustomPacketPayload {

    public static final Type<ClaimDividendPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(WolfOfMinestreet.MODID, "claim_dividend")
    );

    public static final StreamCodec<FriendlyByteBuf, ClaimDividendPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ClaimDividendPacket::itemId,
            ByteBufCodecs.VAR_INT, ClaimDividendPacket::amount,
            ClaimDividendPacket::new
    );

    public static void handle(ClaimDividendPacket packet, IPayloadContext context) {
        if (context.flow().isServerbound()) {
            CompletableFuture.runAsync(() -> {
                Path positionPath = StockMarket.getOrInitPathFile(context.player().getUUID());
                JsonObject root = Position.getFileAsJsonObject(positionPath);
                JsonObject dividends = root.get(StockMarketKeys.DIVIDENDS).getAsJsonObject();
                if (dividends.has(packet.itemId)) {
                    int amount = dividends.get(packet.itemId).getAsInt();
                    Dividend dividend = new Dividend(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(packet.itemId))), amount, context.player());
                    dividend.take(packet.amount);
                    dividend.save();
                    PacketDistributor.sendToPlayer((ServerPlayer) context.player(), new SyncDividendsPacket(new Gson().toJson(dividends)));
                }
            });
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

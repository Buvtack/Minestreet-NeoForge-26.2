package com.yuval.minestreet.client.gui.components;

import com.buvtack.buvtackscore.client.graphics.ModColors;
import com.buvtack.buvtackscore.client.gui.Alignment;
import com.buvtack.buvtackscore.client.gui.DefaultTaskPriorities;
import com.buvtack.buvtackscore.client.gui.ModTask;
import com.buvtack.buvtackscore.client.gui.builders.ModButtonBuilder;
import com.buvtack.buvtackscore.client.gui.builders.ModLabelBuilder;
import com.buvtack.buvtackscore.client.gui.components.ModButton;
import com.buvtack.buvtackscore.client.gui.components.ModEntry;
import com.buvtack.buvtackscore.client.gui.components.ModIcon;
import com.buvtack.buvtackscore.client.gui.components.ModLabel;
import com.buvtack.buvtackscore.client.util.ClientModHelper;
import com.yuval.minestreet.WolfOfMinestreet;
import com.yuval.minestreet.client.MinestreetHelper;
import com.yuval.minestreet.client.gui.MinestreetColors;
import com.yuval.minestreet.common.Dividend;
import com.yuval.minestreet.network.packets.ClaimDividendPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

public class DividendEntry extends ModEntry {

    public static final int WIDTH = 200;
    public static final int HEIGHT = 36;

    private Dividend dividend;

    private ModButton takeButton;
    private ModLabel dividendLabel;
    private ModIcon itemIcon;

    public DividendEntry(int x, int y, Dividend dividend) {
        super(x, y, WIDTH, HEIGHT);
        this.dividend = dividend;

        setBackgroundColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.25F).saturate(0.15F));
        setBorderColor(MinestreetColors.STOCK_LIST_COLOR.alphaify(0.9F).darken(0.75F));

        ModButtonBuilder takeButtonBuilder = new ModButtonBuilder();
        takeButtonBuilder.bounds(right() - 45, centerY() - 10, 40, 20);
        takeButtonBuilder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
        takeButtonBuilder.withVanillaBackground();
        takeButtonBuilder.background(MinestreetColors.BUY);
        takeButtonBuilder.hover(MinestreetColors.BUY.alphaify(0.25F), 3, 1.0F);
        takeButtonBuilder.pressed(MinestreetColors.BUY.alphaify(0.5F));
        takeButtonBuilder.clickSound(SoundEvents.UI_BUTTON_CLICK.value());
        takeButtonBuilder.onClick(() -> {
            WolfOfMinestreet.LOGGER.info("Sending dividend packet to server");
            ClientPacketDistributor.sendToServer(new ClaimDividendPacket(BuiltInRegistries.ITEM.getKey(dividend.getItem().getItem()).toString(), dividend.getAmount()));
        });
        takeButton = takeButtonBuilder.build();
        takeButton.addModWidgets(List.of(
                () -> {
                    ModLabelBuilder labelBuilder = new ModLabelBuilder();
                    labelBuilder.coords(takeButton.width / 2, takeButton.height / 2 - ClientModHelper.font().lineHeight / 2);
                    labelBuilder.alignment(Alignment.CENTER);
                    labelBuilder.content(Component.literal("Take"));
                    labelBuilder.textColor(ModColors.WHITE);
                    labelBuilder.hoverTextColor(ModColors.WHITE.greenify(0.1F));
                    return labelBuilder.build();
                }
        ));
//        takeButton.renderTasks.addTask("updateCoords", new ModTask<>(DefaultTaskPriorities.MEANINGLESS, (graphics, mouseX, mouseY, partialTick) -> {
//            takeButton.setX(contentRight() - 45);
//            takeButton.setY(centerY() - 10);
//        }));

        //modWidgets.add(takeButton);
        //addModWidgets(List.of(() -> takeButton));
        addModWidgets(List.of(
                () -> {
                    ModLabelBuilder builder = new ModLabelBuilder();
                    builder.coords(26, contentTop() + getContentHeight() / 3 - ClientModHelper.font().lineHeight / 2);
                    builder.content(dividend.getItem().getHoverName());
                    builder.textColor(ModColors.WHITE);
                    builder.alignment(Alignment.LEFT);
                    builder.hoverTextColor(ModColors.WHITE.greenify(0.08F).redify(0.08F));
                    dividendLabel = builder.build();
                    return dividendLabel;
                },
                () -> takeButton
        ));

        renderTasks.addTask("displayIcon", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
            graphics.item(dividend.getItem(), left() + 5, contentTop() + getContentHeight() / 3);
            graphics.text(ClientModHelper.font(), "x" + MinestreetHelper.format(dividend.getAmount()), left() + 12, centerY() + 4, ModColors.GOLD.brighten(0.1F).color);
        }));
        renderTasks.addTask("displayTakeButton", new ModTask<>(DefaultTaskPriorities.CONTENT, (graphics, mouseX, mouseY, partialTick) -> {
//            if (hovered(mouseX, mouseY))
//                takeButton.render(graphics, mouseX, mouseY, partialTick);
        }));
        tickTasks.addTask("tickTakeButton", new ModTask<>(() -> {
            //if (hovered())
                //takeButton.tick();
        }));
        tickTasks.addTask("onclick", new ModTask<>(() -> {
            if (pressed()) {
                WolfOfMinestreet.LOGGER.info("Sending dividend packet to server");
                ClientPacketDistributor.sendToServer(new ClaimDividendPacket(BuiltInRegistries.ITEM.getKey(dividend.getItem().getItem()).toString(), dividend.getAmount()));
            }
        }));
    }
}

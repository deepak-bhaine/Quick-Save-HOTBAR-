  package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ExampleModClient implements ClientModInitializer {
    private static KeyMapping unsaveKey;
    private static boolean unsaveMode = false;
    private static final ItemStack[] last = new ItemStack[9];
    private static boolean hasSnapshot = false;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("quicksavehotbar", "main"));
        unsaveKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.quicksavehotbar.unsave", InputConstants.KEY_Y, category));
        ClientTickEvents.END_CLIENT_TICK.register(ExampleModClient::tick);
    }

    private static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            hasSnapshot = false;
            return;
        }

        while (unsaveKey.consumeClick()) {
            unsaveMode = !unsaveMode;
            player.displayClientMessage(
                    Component.literal("Unsave Mode: " + (unsaveMode ? "ON" : "OFF")), true);
        }

        if (!player.isCreative() || !(mc.screen instanceof CreativeModeInventoryScreen)) {
            hasSnapshot = false;
            return;
        }

        int changes = 0;
        boolean added = false;
        boolean removed = false;
        for (int i = 0; i < 9; i++) {
            ItemStack now = player.getInventory().getItem(i);
            if (hasSnapshot && !ItemStack.matches(last[i], now)) {
                changes++;
                if (now.isEmpty()) removed = true; else added = true;
            }
            last[i] = now.copy();
        }
        hasSnapshot = true;

        // Sirf 1 slot badle to save (kai slot badle = preset load hua, skip)
        if (changes == 1 && (added || (removed && unsaveMode))) {
            CreativeModeInventoryScreen.handleHotbarLoadOrSave(
                    mc, player.getInventory().getSelectedSlot(), false, true);
        }
    }
}

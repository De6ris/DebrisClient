package com.github.debris.debrisclient.mixin.client.gui;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface IMixinGuiContainer {
    @Invoker("getHoveredSlot")
    @Nullable SlotWidget dc$getHoveredSlotWidget();

    @Accessor("leftPos")
    int dc$getGuiLeft();
}

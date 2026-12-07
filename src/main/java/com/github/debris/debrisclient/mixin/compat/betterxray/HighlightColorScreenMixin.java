package com.github.debris.debrisclient.mixin.compat.betterxray;

import com.github.debris.debrisclient.compat.ModReference;
import com.github.debris.debrisclient.config.DCCommonConfig;
import com.github.debris.debrisclient.util.BlockUtil;
import com.github.debris.debrisclient.util.InputUtil;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.betterxray.gui.HighlightColorScreen;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(require = @Condition(ModReference.BetterXRay))
@Mixin(HighlightColorScreen.class)
public abstract class HighlightColorScreenMixin extends Screen {
    protected HighlightColorScreenMixin(Component title) {
        super(title);
    }

    // tag id or block id
    @Shadow
    @Final
    private String id;

    @Shadow
    protected abstract void setColor(int color);

    @Inject(method = "onClose", at = @At("HEAD"))
    private void onClose(CallbackInfo ci) {
        if (DCCommonConfig.XRayAutoColor.getBooleanValue() && InputUtil.isCtrlDown()) {
            Block block = BlockUtil.fromBlockOrTag(this.id);
            if (block == Blocks.AIR) return;
            this.setColor(block.defaultMapColor().col);
        }
    }

    @ModifyExpressionValue(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button$Builder;build()Lnet/minecraft/client/gui/components/Button;"))
    private Button modifyDoneButton(Button original) {
        if (DCCommonConfig.XRayAutoColor.getBooleanValue()) {
            original.setTooltip(Tooltip.create(Component.literal("按住ctrl点击以设置为方块地图色")));
        }
        return original;
    }
}

package com.github.debris.debrisclient.mixin.compat.fabricapi;

import com.github.debris.debrisclient.compat.ModReference;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Restriction(require = @Condition(ModReference.ClientCommands))
@Mixin(ClientPlayNetworking.class)
public class ClientPlayNetworkingMixin {
    @Inject(method = "canSend(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;)Z", at = @At("HEAD"), cancellable = true)
    private static void getClientCommandsPrivilege(CustomPacketPayload.Type<?> type, CallbackInfoReturnable<Boolean> cir) {
        if (type.id().equals(Identifier.fromNamespaceAndPath("clientcommands", "opt_in"))) {
            cir.setReturnValue(true);
        }
    }
}

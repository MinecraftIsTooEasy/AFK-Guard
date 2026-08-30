package com.github.hahahha.afk_guard.mixins;

import com.github.hahahha.afk_guard.player.AfkProtectionManager;
import net.minecraft.NetServerHandler;
import net.minecraft.Packet102WindowClick;
import net.minecraft.Packet15Place;
import net.minecraft.Packet16BlockItemSwitch;
import net.minecraft.Packet18Animation;
import net.minecraft.Packet19EntityAction;
import net.minecraft.Packet3Chat;
import net.minecraft.Packet85SimpleSignal;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetServerHandler.class)
public class AfkGuardNetServerHandlerMixin {
    @Shadow
    public ServerPlayer playerEntity;

    @Inject(method = "XXXhandlePlace", at = @At("HEAD"))
    private void afkGuard$markPlaceActivity(Packet15Place packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleSimpleSignal", at = @At("HEAD"))
    private void afkGuard$markSimpleSignalActivity(Packet85SimpleSignal packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleAnimation", at = @At("HEAD"))
    private void afkGuard$markAnimationActivity(Packet18Animation packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleBlockItemSwitch", at = @At("HEAD"))
    private void afkGuard$markHotbarActivity(Packet16BlockItemSwitch packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleWindowClick", at = @At("HEAD"))
    private void afkGuard$markInventoryClickActivity(Packet102WindowClick packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleChat", at = @At("HEAD"))
    private void afkGuard$markChatActivity(Packet3Chat packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }

    @Inject(method = "handleEntityAction", at = @At("HEAD"))
    private void afkGuard$markEntityActionActivity(Packet19EntityAction packet, CallbackInfo ci) {
        AfkProtectionManager.markActive(this.playerEntity);
    }
}

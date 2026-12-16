package rainyxin.ohmycamera.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(ClientPacketListener.class)
public abstract class CommandMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$command(String command, CallbackInfo ci) {
        if (CameraState.command(command)) ci.cancel();
    }
}

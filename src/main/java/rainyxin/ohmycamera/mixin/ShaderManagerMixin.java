package rainyxin.ohmycamera.mixin;

import java.util.Set;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShaderManager.class)
public abstract class ShaderManagerMixin {
    @Invoker("tryTriggerRecovery")
    protected abstract void ohmycamera$recover(Exception error);

    @Redirect(method = "getPostChain", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ShaderManager;tryTriggerRecovery(Ljava/lang/Exception;)V"))
    private void ohmycamera$handleFailure(ShaderManager manager, Exception error, Identifier id, Set<Identifier> targets) {
        if (!"ohmycamera".equals(id.getNamespace())) ohmycamera$recover(error);
    }
}

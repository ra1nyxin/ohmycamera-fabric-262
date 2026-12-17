package rainyxin.ohmycamera.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private CrossFrameResourcePool resourcePool;
    @Shadow @Final private RenderTarget mainRenderTarget;
    @Unique private int ohmycamera$failedFilter = -1;
    @Unique private int ohmycamera$lastFilter = -1;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"))
    private void ohmycamera$filter(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        int filter = CameraState.filter;
        if (!CameraState.active || filter == 0 || filter == ohmycamera$failedFilter) { ohmycamera$lastFilter = -1; return; }
        try {
            Identifier id = Identifier.fromNamespaceAndPath("ohmycamera", "camera/" + CameraState.FILTERS[filter]);
            PostChain chain = Minecraft.getInstance().getShaderManager().getPostChain(id, java.util.Set.of(PostChain.MAIN_TARGET_ID));
            if (chain == null) throw new IllegalStateException("Post effect unavailable: " + id);
            if (filter != ohmycamera$lastFilter) {
                var targets = ((PostChainAccessor) chain).ohmycamera$targets();
                targets.values().forEach(RenderTarget::destroyBuffers);
                targets.clear();
            }
            ohmycamera$lastFilter = filter;
            chain.process(mainRenderTarget, resourcePool);
        } catch (RuntimeException e) {
            ohmycamera$failedFilter = filter;
            e.printStackTrace();
            CameraState.message("Filter unavailable: " + CameraState.FILTERS[filter]);
        }
    }
    @Inject(method = "render", at = @At("TAIL"))
    private void ohmycamera$capture(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        if (CameraState.active && CameraState.capture) { CameraState.capture = false; CameraState.takePhoto(); }
    }
}

package rainyxin.ohmycamera.mixin;
import java.util.Map;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PostChain.class)
public interface PostChainAccessor {
    @Accessor("persistentTargets") Map<Identifier, RenderTarget> ohmycamera$targets();
}

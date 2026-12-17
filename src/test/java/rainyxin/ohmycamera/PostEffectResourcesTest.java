package rainyxin.ohmycamera;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PostEffectResourcesTest {
    @Test void allEffectsReferenceAvailableShaders() throws Exception {
        ClassLoader loader = getClass().getClassLoader();
        List<String> names = List.of("cinema", "fisheye", "contrast", "contrast_high", "soft", "blur_low", "blur_medium", "grayscale", "black_white", "tilt_shift", "warm", "cool", "vintage", "bloom", "bloom_strong", "bokeh_f14", "bokeh_f28", "bokeh_f56", "cyberpunk_neon", "cyberpunk_noir", "cyberpunk_glitch", "vulkan_prism", "vulkan_neon", "vulkan_poster");
        for (String name : names) {
            String path = "assets/ohmycamera/post_effect/camera/" + name + ".json";
            try (var stream = loader.getResourceAsStream(path)) {
                assertNotNull(stream, path);
                var passes = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("passes");
                for (var entry : passes) {
                    var pass = entry.getAsJsonObject();
                    for (String type : List.of("vertex_shader", "fragment_shader")) {
                        String[] id = pass.get(type).getAsString().split(":", 2);
                        String resource = "assets/" + id[0] + "/shaders/" + id[1] + (type.equals("vertex_shader") ? ".vsh" : ".fsh");
                        assertNotNull(loader.getResource(resource), name + ": " + resource);
                    }
                }
            }
        }
    }
}

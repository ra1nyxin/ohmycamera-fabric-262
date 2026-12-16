package rainyxin.ohmycamera;

import com.sun.jna.Platform;
import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class LinuxClipboardTest {
    @Test
    void writesPngToX11Clipboard() throws Exception {
        assumeTrue(Platform.isLinux() && System.getenv("DISPLAY") != null
            && System.getenv("WAYLAND_DISPLAY") == null);
        ImageClipboard.setImage(2, 2, new int[]{0xffff0000, 0xff00ff00, 0xff0000ff, 0xffffffff});
        Process reader = new ProcessBuilder("xclip", "-selection", "clipboard", "-t", "image/png", "-o")
            .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        byte[] png = reader.getInputStream().readAllBytes();
        assertTrue(reader.waitFor(5, TimeUnit.SECONDS));
        assertEquals(0, reader.exitValue());
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        assertNotNull(image);
        assertEquals(2, image.getWidth());
        assertEquals(2, image.getHeight());
        assertEquals(0xffff0000, image.getRGB(0, 0));
        assertEquals(0xff00ff00, image.getRGB(1, 0));
        assertEquals(0xff0000ff, image.getRGB(0, 1));
        assertEquals(0xffffffff, image.getRGB(1, 1));
    }
}

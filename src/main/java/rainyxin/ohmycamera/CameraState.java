package rainyxin.ohmycamera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public final class CameraState {
    public static boolean active, haveAngles, rightDown, capture;
    public static double x, y, z, speed = 1.0;
    public static float yaw, pitch, roll, zoom = 1;
    public static int filter;
    public static final int[] FILTERS = {0, 0x30709aff, 0x30ffb060, 0x405a4030, 0x30404040, 0x30ff70b0};
    private CameraState() {}

    public static boolean command(String input) {
        String[] p = input.trim().split("\\s+");
        if (p.length == 0 || !p[0].equalsIgnoreCase("ohmycamera")) return false;
        Minecraft mc = Minecraft.getInstance();
        if (p.length == 2 && p[1].equalsIgnoreCase("off")) { active = false; rightDown = false; message("Camera off"); return true; }
        if (p.length == 2 && p[1].equalsIgnoreCase("on")) {
            if (mc.player == null) { message("Join a world first"); return true; }
            Vec3 pos = mc.player.getEyePosition(); x = pos.x; y = pos.y; z = pos.z;
            if (!haveAngles) { yaw = mc.player.getYRot(); pitch = mc.player.getXRot(); haveAngles = true; }
            active = true; message("Camera on"); return true;
        }
        if (p.length == 5 && p[1].equalsIgnoreCase("set") && p[2].equalsIgnoreCase("freecam") && p[3].equalsIgnoreCase("speed")) {
            try { double value = Double.parseDouble(p[4]); if (!Double.isFinite(value) || value <= 0 || value > 20) throw new NumberFormatException(); speed = value; message("Freecam speed: " + speed); }
            catch (NumberFormatException e) { message("Speed must be between 0 and 20"); }
            return true;
        }
        message("Usage: /ohmycamera on|off or /ohmycamera set freecam speed <value>"); return true;
    }

    public static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(text), false);
    }

    public static void move(Input input) {
        double forward = (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0);
        double side = (input.right() ? 1 : 0) - (input.left() ? 1 : 0);
        double vertical = (input.jump() ? 1 : 0) - (input.shift() ? 1 : 0);
        double length = Math.sqrt(forward * forward + side * side + vertical * vertical);
        if (length == 0) return;
        double a = Math.toRadians(yaw), step = speed * 0.25 / length;
        x += (-Math.sin(a) * forward + Math.cos(a) * side) * step;
        z += (Math.cos(a) * forward + Math.sin(a) * side) * step;
        y += vertical * step;
    }

    public static void takePhoto() {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> {
            try (image) {
                BufferedImage output = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for (int yy = 0; yy < image.getHeight(); yy++) for (int xx = 0; xx < image.getWidth(); xx++) output.setRGB(xx, yy, image.getPixel(xx, yy));
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new Transferable() {
                    public DataFlavor[] getTransferDataFlavors() { return new DataFlavor[]{DataFlavor.imageFlavor}; }
                    public boolean isDataFlavorSupported(DataFlavor f) { return DataFlavor.imageFlavor.equals(f); }
                    public Object getTransferData(DataFlavor f) throws java.awt.datatransfer.UnsupportedFlavorException { if (!isDataFlavorSupported(f)) throw new java.awt.datatransfer.UnsupportedFlavorException(f); return output; }
                }, null);
                playShutter();
                mc.execute(() -> message("Photo copied to clipboard"));
            } catch (Exception e) { mc.execute(() -> message("Clipboard failed: " + e.getMessage())); }
        });
    }

    private static void playShutter() {
        Thread.ofVirtual().start(() -> {
            try {
                AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                byte[] pcm = new byte[4410];
                long noise = 1234567;
                for (int i = 0; i < pcm.length / 2; i++) {
                    noise = noise * 1664525 + 1013904223;
                    double envelope = Math.exp(-i / 300.0);
                    short sample = (short)(((noise >>> 16) % 65536 - 32768) * envelope * 0.35);
                    pcm[i * 2] = (byte)sample;
                    pcm[i * 2 + 1] = (byte)(sample >> 8);
                }
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(pcm, 0, pcm.length);
                    line.drain();
                }
            } catch (Exception ignored) { }
        });
    }
}

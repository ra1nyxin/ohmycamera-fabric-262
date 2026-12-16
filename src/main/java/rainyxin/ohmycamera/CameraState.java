package rainyxin.ohmycamera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CameraState {
    public static boolean active, haveAngles, rightDown, capture;
    public static double x, y, z, speed = 1.0;
    public static double previousX, previousY, previousZ;
    public static float yaw, pitch, roll, zoom = 1;
    public static int filter;
    private static final AtomicBoolean PHOTO_BUSY = new AtomicBoolean();
    public static final String[] FILTERS = {"none", "cinema", "fisheye", "contrast", "contrast_high", "soft", "blur_low", "blur_medium", "grayscale", "black_white", "tilt_shift", "warm", "cool", "vintage", "bloom", "bloom_strong", "bokeh_f14", "bokeh_f28", "bokeh_f56", "cyberpunk_neon", "cyberpunk_noir", "cyberpunk_glitch"};
    private CameraState() {}

    public static boolean command(String input) {
        String[] p = input.trim().split("\\s+");
        if (p.length == 0 || !p[0].equalsIgnoreCase("ohmycamera")) return false;
        Minecraft mc = Minecraft.getInstance();
        if (p.length == 2 && p[1].equalsIgnoreCase("off")) { active = false; rightDown = false; message("Camera off"); return true; }
        if (p.length == 2 && p[1].equalsIgnoreCase("on")) {
            if (mc.player == null) { message("Join a world first"); return true; }
            Vec3 pos = mc.player.getEyePosition(); x = previousX = pos.x; y = previousY = pos.y; z = previousZ = pos.z;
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
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal(text));
    }

    public static void move(Input input) {
        double forward = (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0);
        previousX = x; previousY = y; previousZ = z;
        double side = (input.left() ? 1 : 0) - (input.right() ? 1 : 0);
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
        if (!PHOTO_BUSY.compareAndSet(false, true)) { message("A photo is already being copied"); return; }
        playShutter();
        try {
            Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> Thread.ofVirtual().start(() -> {
                try (image) {
                    ImageClipboard.setImage(image.getWidth(), image.getHeight(), image.getPixels());
                    mc.execute(() -> message("Photo copied to clipboard"));
                } catch (Throwable e) {
                    e.printStackTrace();
                    mc.execute(() -> message("Clipboard failed: " + e.getClass().getSimpleName() + ": " + e.getMessage()));
                } finally { PHOTO_BUSY.set(false); }
            }));
        } catch (Throwable e) {
            PHOTO_BUSY.set(false);
            e.printStackTrace();
            message("Screenshot failed: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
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

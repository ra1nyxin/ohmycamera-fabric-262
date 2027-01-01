package rainyxin.ohmycamera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CameraState {
    public static boolean active, haveAngles, rightDown, capture;
    public static double x, y, z, speed = 1.0;
    public static double previousX, previousY, previousZ;
    public static float yaw, pitch, roll, zoom = 1;
    public static int filter;
    public static boolean syncPos = true;
    private static Vec3 followOrigin;
    private static net.minecraft.client.multiplayer.ClientLevel cameraLevel;
    private static final SoundEvent SHUTTER = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("ohmycamera", "shutter"));
    private static final AtomicBoolean PHOTO_BUSY = new AtomicBoolean();
    public static final String[] FILTERS = {"none", "cinema", "fisheye", "contrast", "contrast_high", "soft", "blur_low", "blur_medium", "grayscale", "black_white", "tilt_shift", "warm", "cool", "vintage", "bloom", "bloom_strong", "bokeh_f14", "bokeh_f28", "bokeh_f56", "cyberpunk_neon", "cyberpunk_noir", "cyberpunk_glitch", "motion_blur", "motion_blur_strong", "trails", "trails_strong", "film", "old_film", "vintage_grain", "warm_vintage", "cool_vintage", "vulkan_prism", "vulkan_neon", "vulkan_poster"};
    private CameraState() {}

    public static boolean command(String input) {
        String[] p = input.trim().split("\\s+");
        if (p.length == 0 || !p[0].equalsIgnoreCase("ohmycamera")) return false;
        Minecraft mc = Minecraft.getInstance();
        if (p.length == 3 && p[1].equalsIgnoreCase("syncpos") && (p[2].equalsIgnoreCase("on") || p[2].equalsIgnoreCase("off"))) {
            setSyncPos(p[2].equalsIgnoreCase("on"));
            message("Position sync: " + (syncPos ? "on" : "off"));
            return true;
        }
        if (p.length == 2 && p[1].equalsIgnoreCase("reset")) { reset(); message("Camera settings reset"); return true; }
        if (p.length == 2 && p[1].equalsIgnoreCase("off")) { active = false; rightDown = false; message("Camera off"); return true; }
        if (p.length == 2 && p[1].equalsIgnoreCase("on")) {
            if (mc.player == null) { message("Join a world first"); return true; }
            Vec3 pos = mc.player.getEyePosition(); x = previousX = pos.x; y = previousY = pos.y; z = previousZ = pos.z;
            if (!haveAngles) { yaw = mc.player.getYRot(); pitch = mc.player.getXRot(); haveAngles = true; }
            cameraLevel = mc.level; active = true; followOrigin = playerPosition(mc); message("Camera on"); return true;
        }
        if (p.length == 5 && p[1].equalsIgnoreCase("set") && p[2].equalsIgnoreCase("freecam") && p[3].equalsIgnoreCase("speed")) {
            try { double value = Double.parseDouble(p[4]); if (!Double.isFinite(value) || value <= 0 || value > 20) throw new NumberFormatException(); speed = value; message("Freecam speed: " + speed); }
            catch (NumberFormatException e) { message("Speed must be between 0 and 20"); }
            return true;
        }
        message("Usage: /ohmycamera on|off|reset|syncpos on|off or /ohmycamera set freecam speed <value>"); return true;
    }

    public static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal(text));
    }

    public static void resetView() {
        double previousSpeed = speed;
        boolean previousSync = syncPos;
        reset();
        speed = previousSpeed;
        syncPos = previousSync;
    }

    public static void reset() {
        Minecraft mc = Minecraft.getInstance();
        syncPos = true; followOrigin = null;
        speed = 1.0; zoom = 1.0f; roll = 0; filter = 0; rightDown = false; capture = false;
        if (mc.player != null && mc.level != null) {
            Vec3 pos = mc.player.getEyePosition();
            x = previousX = pos.x; y = previousY = pos.y; z = previousZ = pos.z;
            yaw = mc.player.getYRot(); pitch = mc.player.getXRot(); haveAngles = true;
            if (active) { cameraLevel = mc.level; followOrigin = playerPosition(mc); }
        } else {
            x = y = z = previousX = previousY = previousZ = 0;
            yaw = pitch = 0; haveAngles = false; active = false; cameraLevel = null;
        }
    }

    public static void checkWorld(Minecraft mc) {
        if (active && (mc.level == null || mc.player == null || mc.level != cameraLevel)) {
            active = false; rightDown = false; capture = false; cameraLevel = null; followOrigin = null;
        }
    }

    public static boolean vulkanActive() {
        var device = com.mojang.blaze3d.systems.RenderSystem.tryGetDevice();
        return device != null && "Vulkan".equalsIgnoreCase(device.getDeviceInfo().backendName());
    }

    public static void cycleFilter(int direction) {
        int next = filter;
        do { next = Math.floorMod(next + direction, FILTERS.length); } while (!vulkanActive() && next >= FILTERS.length - 3);
        filter = next;
        filterMessage();
    }

    private static Vec3 playerPosition(Minecraft mc) {
        float partial = Math.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0f, 1f);
        return mc.player.getPosition(partial);
    }

    public static Vec3 followOffset(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || !syncPos || followOrigin == null || mc.player == null || mc.level != cameraLevel) return Vec3.ZERO;
        return mc.player.getPosition(partial).subtract(followOrigin);
    }

    private static void setSyncPos(boolean enabled) {
        if (syncPos == enabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (active && mc.player != null && mc.level == cameraLevel) {
            if (syncPos && followOrigin != null) {
                Vec3 offset = playerPosition(mc).subtract(followOrigin);
                x += offset.x; y += offset.y; z += offset.z;
                previousX += offset.x; previousY += offset.y; previousZ += offset.z;
            }
            followOrigin = enabled ? playerPosition(mc) : null;
        } else followOrigin = null;
        syncPos = enabled;
    }

    public static void filterMessage() {
        Minecraft.getInstance().gui.hud.setOverlayMessage(Component.literal("Filter: " + FILTERS[filter]), false);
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
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(SHUTTER), 1.0f, 1.0f));
    }
}

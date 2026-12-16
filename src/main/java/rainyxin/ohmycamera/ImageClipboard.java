package rainyxin.ohmycamera;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.BaseTSD.SIZE_T;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

/** Native image clipboard without AWT's system clipboard or temporary files. */
public final class ImageClipboard {
    private ImageClipboard() {}

    public static void setImage(int width, int height, int[] pixels) throws Exception {
        if (width <= 0 || height <= 0 || (long) width * height != pixels.length)
            throw new IllegalArgumentException("Invalid image dimensions");
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, pixels, 0, width);
        ByteArrayOutputStream encoded = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "png", encoded)) throw new IllegalStateException("PNG encoder unavailable");
        if (Platform.isWindows()) setWindows(image, encoded.toByteArray());
        else if (Platform.isMac()) setMac(encoded.toByteArray());
        else if (Platform.isLinux()) setLinux(encoded.toByteArray());
        else throw new UnsupportedOperationException("Image clipboard supports Windows, macOS and Linux");
    }

    private static void setLinux(byte[] png) throws Exception {
        boolean wayland = System.getenv("WAYLAND_DISPLAY") != null;
        boolean x11 = System.getenv("DISPLAY") != null;
        List<String[]> candidates = new ArrayList<>();
        if (wayland) candidates.add(new String[]{"wl-copy", "--type", "image/png"});
        if (x11) candidates.add(new String[]{"xclip", "-selection", "clipboard", "-t", "image/png", "-i"});
        if (candidates.isEmpty()) throw new IOException("No Wayland or X11 display is available");
        List<String> errors = new ArrayList<>();
        for (String[] command : candidates) {
            try {
                Process process = new ProcessBuilder(command)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
                FutureTask<Void> writer = new FutureTask<>(() -> {
                    try (var input = process.getOutputStream()) { input.write(png); }
                    return null;
                });
                Thread.ofVirtual().start(writer);
                try {
                    writer.get(10, TimeUnit.SECONDS);
                    if (!process.waitFor(10, TimeUnit.SECONDS)) throw new IOException("timed out");
                    if (process.exitValue() != 0) throw new IOException("exit code " + process.exitValue());
                    return;
                } finally {
                    if (process.isAlive()) process.destroyForcibly();
                    writer.cancel(true);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw e;
            } catch (Exception e) {
                errors.add(command[0] + ": " + e.getClass().getSimpleName() + " " + e.getMessage());
            }
        }
        throw new IOException("Install wl-clipboard (Wayland) or xclip (X11), and check display access: " + String.join("; ", errors));
    }

    public interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        boolean OpenClipboard(Pointer owner);
        boolean EmptyClipboard();
        int RegisterClipboardFormat(String name);
        Pointer SetClipboardData(int format, Pointer memory);
        boolean CloseClipboard();
    }
    public interface Kernel32 extends StdCallLibrary {
        Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GlobalAlloc(int flags, SIZE_T bytes);
        Pointer GlobalLock(Pointer memory);
        boolean GlobalUnlock(Pointer memory);
        Pointer GlobalFree(Pointer memory);
    }
    private static Pointer allocate(byte[] bytes) {
        Pointer handle = Kernel32.INSTANCE.GlobalAlloc(2, new SIZE_T(bytes.length));
        if (handle == null) throw new IllegalStateException("GlobalAlloc failed: " + Native.getLastError());
        Pointer data = Kernel32.INSTANCE.GlobalLock(handle);
        if (data == null) {
            Kernel32.INSTANCE.GlobalFree(handle);
            throw new IllegalStateException("GlobalLock failed: " + Native.getLastError());
        }
        try { data.write(0, bytes, 0, bytes.length); }
        finally { Kernel32.INSTANCE.GlobalUnlock(handle); }
        return handle;
    }
    private static void setWindows(BufferedImage image, byte[] png) throws Exception {
        int width = image.getWidth(), height = image.getHeight();
        int stride = Math.toIntExact(((long) width * 3 + 3) & ~3L);
        byte[] dib = new byte[Math.toIntExact(40L + (long) stride * height)];
        java.nio.ByteBuffer header = java.nio.ByteBuffer.wrap(dib).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        header.putInt(40).putInt(width).putInt(height).putShort((short) 1).putShort((short) 24);
        header.putInt(0).putInt(stride * height);
        for (int y = 0; y < height; y++) {
            int at = 40 + (height - y - 1) * stride;
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                dib[at++] = (byte) rgb; dib[at++] = (byte) (rgb >>> 8); dib[at++] = (byte) (rgb >>> 16);
            }
        }
        int pngFormat = User32.INSTANCE.RegisterClipboardFormat("PNG");
        if (pngFormat == 0) throw new IllegalStateException("RegisterClipboardFormat failed: " + Native.getLastError());
        Pointer pngHandle = allocate(png), dibHandle = null;
        try {
            dibHandle = allocate(dib);
            boolean opened = false;
            for (int i = 0; i < 20 && !opened; i++) {
                opened = User32.INSTANCE.OpenClipboard(User32.INSTANCE.GetForegroundWindow());
                if (!opened) Thread.sleep(50);
            }
            if (!opened) throw new IllegalStateException("Could not open clipboard: " + Native.getLastError());
            try {
                if (!User32.INSTANCE.EmptyClipboard()) throw new IllegalStateException("EmptyClipboard failed: " + Native.getLastError());
                if (User32.INSTANCE.SetClipboardData(pngFormat, pngHandle) == null) throw new IllegalStateException("PNG clipboard failed: " + Native.getLastError());
                pngHandle = null;
                if (User32.INSTANCE.SetClipboardData(8, dibHandle) == null) throw new IllegalStateException("DIB clipboard failed: " + Native.getLastError());
                dibHandle = null;
            } finally { User32.INSTANCE.CloseClipboard(); }
        } finally {
            if (pngHandle != null) Kernel32.INSTANCE.GlobalFree(pngHandle);
            if (dibHandle != null) Kernel32.INSTANCE.GlobalFree(dibHandle);
        }
    }

    private static void setMac(byte[] png) {
        NativeLibrary.getInstance("/System/Library/Frameworks/AppKit.framework/AppKit");
        NativeLibrary objc = NativeLibrary.getInstance("objc");
        Function getClass = objc.getFunction("objc_getClass"), selector = objc.getFunction("sel_registerName"), send = objc.getFunction("objc_msgSend");
        Pointer poolClass = getClass.invokePointer(new Object[]{"NSAutoreleasePool"});
        Pointer pool = send.invokePointer(new Object[]{poolClass, selector.invokePointer(new Object[]{"new"})});
        try (Memory bytes = new Memory(png.length)) {
            bytes.write(0, png, 0, png.length);
            Pointer pasteboardClass = getClass.invokePointer(new Object[]{"NSPasteboard"});
            Pointer board = send.invokePointer(new Object[]{pasteboardClass, selector.invokePointer(new Object[]{"generalPasteboard"})});
            Pointer dataClass = getClass.invokePointer(new Object[]{"NSData"});
            Pointer data = send.invokePointer(new Object[]{dataClass, selector.invokePointer(new Object[]{"dataWithBytes:length:"}), bytes, (long) png.length});
            Pointer stringClass = getClass.invokePointer(new Object[]{"NSString"});
            Pointer type = send.invokePointer(new Object[]{stringClass, selector.invokePointer(new Object[]{"stringWithUTF8String:"}), "public.png"});
            if (board == null || data == null || type == null) throw new IllegalStateException("macOS pasteboard unavailable");
            send.invokeLong(new Object[]{board, selector.invokePointer(new Object[]{"clearContents"})});
            if (send.invokeInt(new Object[]{board, selector.invokePointer(new Object[]{"setData:forType:"}), data, type}) == 0)
                throw new IllegalStateException("macOS pasteboard rejected PNG");
        } finally {
            if (pool != null) send.invokeVoid(new Object[]{pool, selector.invokePointer(new Object[]{"drain"})});
        }
    }
}

package rainyxin.ohmycamera;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.BaseTSD.SIZE_T;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/** Copies a 32-bit DIB to the Windows clipboard without AWT or temporary files. */
public final class WindowsClipboard {
    private static final int CF_DIB = 8;
    private static final int GMEM_MOVEABLE = 2;

    public interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        Pointer GetDesktopWindow();
        boolean OpenClipboard(Pointer owner);
        boolean EmptyClipboard();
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

    private WindowsClipboard() {}

    public static void setImage(int width, int height, int[] argb) throws Exception {
        if (!Platform.isWindows()) throw new UnsupportedOperationException("Image clipboard currently requires Windows");
        if (width <= 0 || height <= 0 || (long)width * height != argb.length) throw new IllegalArgumentException("Invalid image dimensions");
        long pixelBytes = Math.multiplyExact((long)argb.length, 4L);
        if (pixelBytes > Integer.MAX_VALUE - 40L) throw new IllegalArgumentException("Image is too large");
        Pointer handle = Kernel32.INSTANCE.GlobalAlloc(GMEM_MOVEABLE, new SIZE_T(pixelBytes + 40L));
        if (handle == null) throw new IllegalStateException("GlobalAlloc failed: " + Native.getLastError());
        boolean transferred = false;
        try {
            Pointer data = Kernel32.INSTANCE.GlobalLock(handle);
            if (data == null) throw new IllegalStateException("GlobalLock failed: " + Native.getLastError());
            try {
                data.clear(pixelBytes + 40L);
                data.setInt(0, 40);
                data.setInt(4, width);
                data.setInt(8, -height);
                data.setShort(12, (short)1);
                data.setShort(14, (short)32);
                data.setInt(20, (int)pixelBytes);
                data.write(40, argb, 0, argb.length);
            } finally { Kernel32.INSTANCE.GlobalUnlock(handle); }

            Pointer owner = User32.INSTANCE.GetForegroundWindow();
            if (owner == null) owner = User32.INSTANCE.GetDesktopWindow();
            boolean opened = false;
            for (int attempt = 0; attempt < 10 && !opened; attempt++) {
                opened = User32.INSTANCE.OpenClipboard(owner);
                if (!opened) Thread.sleep(40);
            }
            if (!opened) throw new IllegalStateException("Could not open clipboard: " + Native.getLastError());
            try {
                if (!User32.INSTANCE.EmptyClipboard()) throw new IllegalStateException("EmptyClipboard failed: " + Native.getLastError());
                if (User32.INSTANCE.SetClipboardData(CF_DIB, handle) == null) throw new IllegalStateException("SetClipboardData failed: " + Native.getLastError());
                transferred = true;
            } finally { User32.INSTANCE.CloseClipboard(); }
        } finally {
            if (!transferred) Kernel32.INSTANCE.GlobalFree(handle);
        }
    }
}

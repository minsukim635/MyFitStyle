import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;

/**
 * 화면 해상도와 작업 표시줄 영역을 고려해 창 크기를 안전하게 조정한다.
 */
public final class AppWindowManager {
    private AppWindowManager() {
    }

    public static void applyMainWindowSize(Window window) {
        Rectangle usable = getUsableScreenBounds(window);
        int width = Math.min(1280, Math.max(960, usable.width - 40));
        int height = Math.min(1000, Math.max(700, usable.height - 40));
        window.setSize(width, height);
        window.setLocation(
                usable.x + Math.max(0, (usable.width - width) / 2),
                usable.y + Math.max(0, (usable.height - height) / 2));
    }

    public static void applyDialogSize(Window dialog, int preferredWidth, int preferredHeight) {
        Rectangle usable = getUsableScreenBounds(dialog);
        int width = Math.min(preferredWidth, Math.max(420, usable.width - 60));
        int height = Math.min(preferredHeight, Math.max(560, usable.height - 60));
        dialog.setSize(width, height);
        dialog.setLocation(
                usable.x + Math.max(0, (usable.width - width) / 2),
                usable.y + Math.max(0, (usable.height - height) / 2));
    }

    public static Dimension getContentAreaHint(Window window) {
        Rectangle usable = getUsableScreenBounds(window);
        return new Dimension(
                Math.max(900, usable.width - 80),
                Math.max(620, usable.height - 100));
    }

    private static Rectangle getUsableScreenBounds(Window window) {
        GraphicsConfiguration configuration = window.getGraphicsConfiguration();
        Rectangle bounds;
        if (configuration != null) {
            bounds = configuration.getBounds();
        } else {
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            bounds = new Rectangle(0, 0, screen.width, screen.height);
        }

        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(
                configuration != null
                        ? configuration
                        : java.awt.GraphicsEnvironment
                                .getLocalGraphicsEnvironment()
                                .getDefaultScreenDevice()
                                .getDefaultConfiguration());

        return new Rectangle(
                bounds.x + insets.left,
                bounds.y + insets.top,
                Math.max(1, bounds.width - insets.left - insets.right),
                Math.max(1, bounds.height - insets.top - insets.bottom));
    }
}

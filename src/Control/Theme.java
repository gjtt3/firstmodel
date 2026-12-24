package Control;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

/** Shared colours and look-and-feel settings. Call install() before creating any window. */
public final class Theme {
    public static final Color NAVY       = new Color(0x0F1E3D);
    public static final Color NAVY_LIGHT = new Color(0x1D3A6E);
    public static final Color ACCENT     = new Color(0x2F6BFF);
    public static final Color MUTED      = new Color(0x6B7280);
    public static final Color SIDE_TEXT  = new Color(0xC7D2E5);
    public static final Color SIDE_MUTED = new Color(0x7F8FB0);
    public static final Color BORDER     = new Color(0xE5E7EB);

    private Theme() {}

    public static void install() {
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 11);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.rowHeight", 26);
        UIManager.put("TableHeader.height", 30);
        FlatLightLaf.setup();
    }

    /** The current UI font at another size, so Chinese text keeps its font fallback. */
    public static Font font(int style, float size) {
        return UIManager.getFont("defaultFont").deriveFont(style, size);
    }
}

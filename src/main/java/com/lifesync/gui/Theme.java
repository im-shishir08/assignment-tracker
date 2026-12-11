package com.lifesync.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * One place for every colour and font in the app.
 * Light: white paper, cool grey frame, ink-blue accent.
 * Dark: soft charcoal, same structure, lighter ink-blue accent.
 */
public final class Theme {

    private Theme() {}

    // Current palette. Values are swapped by install(dark) and read when panels are built.
    public static Color BG, SURFACE, SURFACE_ALT, BORDER, SELECTION, HOVER;
    public static Color TEXT, MUTED, ON_ACCENT;
    public static Color ACCENT, INFO, SUCCESS, WARNING, DANGER, PURPLE, NEUTRAL;

    private static boolean dark;

    static {
        setPalette(false);
    }

    public static boolean isDark() {
        return dark;
    }

    private static void setPalette(boolean useDark) {
        dark = useDark;
        if (useDark) {
            BG          = new Color(0x15171C);
            SURFACE     = new Color(0x1D2027);
            SURFACE_ALT = new Color(0x252932);
            BORDER      = new Color(0x2E333D);
            SELECTION   = new Color(0x2A3454);
            HOVER       = new Color(0x232733);
            TEXT        = new Color(0xE6E8EC);
            MUTED       = new Color(0x969DAB);
            ON_ACCENT   = new Color(0x11141A);
            ACCENT      = new Color(0x8EA6F2);
            INFO        = new Color(0x6FB0DD);
            SUCCESS     = new Color(0x5CC08F);
            WARNING     = new Color(0xE0A84A);
            DANGER      = new Color(0xE2777C);
            PURPLE      = new Color(0xA596E0);
            NEUTRAL     = new Color(0x8A93A6);
        } else {
            BG          = new Color(0xF4F5F7);
            SURFACE     = new Color(0xFFFFFF);
            SURFACE_ALT = new Color(0xF0F2F5);
            BORDER      = new Color(0xE3E6EB);
            SELECTION   = new Color(0xE7ECF9);
            HOVER       = new Color(0xF6F8FD);
            TEXT        = new Color(0x1C2230);
            MUTED       = new Color(0x6B7385);
            ON_ACCENT   = new Color(0xFFFFFF);
            ACCENT      = new Color(0x3451B2);
            INFO        = new Color(0x2F7FB5);
            SUCCESS     = new Color(0x2E9467);
            WARNING     = new Color(0xC2811C);
            DANGER      = new Color(0xC8484F);
            PURPLE      = new Color(0x6E5BB5);
            NEUTRAL     = new Color(0x5A6478);
        }
    }

    // ---------- Fonts ----------
    private static final String FAMILY = pickFamily();
    private static final Map<String, Font> CACHE = new HashMap<>();

    private static String pickFamily() {
        try {
            List<String> installed = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getAvailableFontFamilyNames());
            for (String f : new String[] {"Inter", "Segoe UI", "SF Pro Text",
                    "Helvetica Neue", "Noto Sans", "Ubuntu"}) {
                if (installed.contains(f)) return f;
            }
        } catch (Exception ignored) {
            // headless or no font list
        }
        return Font.SANS_SERIF;
    }

    /** Same style/size the old code asked for, with oversized headings evened out. */
    public static Font font(int style, int size) {
        int s = (size >= 22 && size <= 32) ? 24 : size;
        String key = style + ":" + s;
        return CACHE.computeIfAbsent(key, k -> new Font(FAMILY, style, s));
    }

    /** Applies the light look and feel. */
    public static void install() {
        install(false);
    }

    /** Applies the light or dark look and feel. Windows built afterwards use it. */
    public static void install(boolean useDark) {
        setPalette(useDark);

        Map<String, String> extra = new HashMap<>();
        extra.put("@accentColor", hex(ACCENT));
        extra.put("@background", hex(BG));
        extra.put("@foreground", hex(TEXT));
        FlatLaf.setGlobalExtraDefaults(extra);

        try {
            UIManager.setLookAndFeel(useDark ? new FlatDarkLaf() : new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("Could not load FlatLaf. Using default Swing theme.");
            return;
        }

        UIManager.put("defaultFont", font(Font.PLAIN, 13));

        UiEffects.install();

        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("Button.borderColor", BORDER);
        UIManager.put("Button.default.background", ACCENT);
        UIManager.put("Button.default.foreground", ON_ACCENT);

        UIManager.put("Table.rowHeight", 34);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionInactiveBackground", SELECTION);
        UIManager.put("Table.selectionInactiveForeground", TEXT);
        UIManager.put("TableHeader.height", 34);
        UIManager.put("TableHeader.separatorColor", SURFACE_ALT);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("TableHeader.foreground", MUTED);

        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.track", SURFACE);
        UIManager.put("ScrollPane.border", new RoundedBorder(BORDER));

        UIManager.put("TabbedPane.selectedBackground", SURFACE);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.tabHeight", 36);

        UIManager.put("ProgressBar.arc", 999);
        UIManager.put("ProgressBar.foreground", ACCENT);
        UIManager.put("ProgressBar.background", SURFACE_ALT);

        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", BG);
        UIManager.put("TitledBorder.titleColor", MUTED);
        UIManager.put("ToolTip.background", TEXT);
        UIManager.put("ToolTip.foreground", ON_ACCENT);
    }

    // ---------- Logo ----------

    private static java.awt.image.BufferedImage logo;

    /** The app logo (Logo1.png from resources), or null if it can't be found. */
    public static java.awt.Image logo() {
        if (logo == null) {
            try {
                java.net.URL url = Theme.class.getResource("/Logo1.png");
                if (url != null) {
                    logo = javax.imageio.ImageIO.read(url);
                } else {
                    java.io.File f = new java.io.File("src/main/resources/Logo1.png");
                    if (f.exists()) logo = javax.imageio.ImageIO.read(f);
                }
            } catch (Exception e) {
                System.err.println("Could not load Logo1.png: " + e.getMessage());
            }
        }
        return logo;
    }

    /** Logo scaled smoothly to a square icon of the given size. */
    public static javax.swing.Icon logoIcon(int size) {
        java.awt.Image img = logo();
        if (img == null) return null;
        return new javax.swing.ImageIcon(img.getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH));
    }

    /** Several sizes for window and taskbar icons. */
    public static java.util.List<java.awt.Image> logoSizes() {
        java.awt.Image img = logo();
        java.util.List<java.awt.Image> list = new java.util.ArrayList<>();
        if (img == null) return list;
        for (int s : new int[] {16, 24, 32, 48, 64, 128, 256}) {
            list.add(img.getScaledInstance(s, s, java.awt.Image.SCALE_SMOOTH));
        }
        return list;
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}

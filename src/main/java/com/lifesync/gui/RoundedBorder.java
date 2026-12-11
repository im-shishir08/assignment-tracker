package com.lifesync.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JScrollPane;
import javax.swing.border.AbstractBorder;

/**
 * A thin outline with slightly rounded corners, used for every content box.
 * A "box" variant keeps a few pixels around itself so a soft shadow can appear on hover.
 */
public class RoundedBorder extends AbstractBorder {

    public static final int ARC = 12;

    private final Color color;
    private final int thickness;
    private final int margin;

    public RoundedBorder(Color color) {
        this(color, 1, 0);
    }

    public RoundedBorder(Color color, int thickness) {
        this(color, thickness, 0);
    }

    public RoundedBorder(Color color, int thickness, int margin) {
        this.color = color;
        this.thickness = Math.max(1, thickness);
        this.margin = Math.max(0, margin);
    }

    /** Drop-in for BorderFactory.createLineBorder(color). */
    public static RoundedBorder of(Color color) {
        return new RoundedBorder(color);
    }

    /** Drop-in for BorderFactory.createLineBorder(color, thickness). */
    public static RoundedBorder of(Color color, int thickness) {
        return new RoundedBorder(color, thickness);
    }

    /** Same outline, with room around it for the hover shadow. */
    RoundedBorder asBox(int shadowMargin) {
        return new RoundedBorder(color, thickness, shadowMargin);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int bx = x + margin, by = y + margin, bw = w - 2 * margin, bh = h - 2 * margin;
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(bx, by, bw, bh, ARC, ARC);

        // Fill the inner ring so content under the inset looks continuous.
        Insets in = getBorderInsets(c);
        Area ring = new Area(shape);
        ring.subtract(new Area(new Rectangle(x + in.left, y + in.top,
                w - in.left - in.right, h - in.top - in.bottom)));
        g2.setColor(innerColor(c));
        g2.fill(ring);

        // Everything outside the rounded shape takes the colour behind the box.
        Area outside = new Area(new Rectangle(x, y, w, h));
        outside.subtract(new Area(shape));
        g2.setColor(outsideColor(c));
        g2.fill(outside);

        // Hover (driven by UiEffects): soft shadow + accent outline.
        float p = UiEffects.ease(UiEffects.progress(c));

        if (p > 0f && margin > 0) {
            g2.setClip(outside);
            // Light: a soft dark shadow. Dark: shadows vanish on charcoal, so a faint accent glow instead.
            Color tone = Theme.isDark() ? Theme.ACCENT : Color.BLACK;
            int base = Theme.isDark() ? 105 : 38;
            for (int i = margin; i >= 1; i--) {
                float t = 1f - (i - 1f) / margin;           // stronger close to the box
                int a = Math.min(255, Math.round(base * p * t * (Theme.isDark() ? (0.35f + 0.65f * t) : t)));
                g2.setColor(new Color(tone.getRed(), tone.getGreen(), tone.getBlue(), a));
                g2.fill(new RoundRectangle2D.Float(
                        bx - i + 0.5f, by - i + 2.5f, bw + 2 * i - 1, bh + 2 * i - 2,
                        ARC + 2 * i, ARC + 2 * i));
            }
            g2.setClip(null);
        }

        Color outline = p > 0f ? UiEffects.mix(color, Theme.ACCENT, 0.7f * p) : color;
        g2.setColor(outline);
        g2.setStroke(new BasicStroke(thickness));
        float o = thickness / 2f;
        g2.draw(new RoundRectangle2D.Float(bx + o, by + o, bw - thickness, bh - thickness, ARC, ARC));
        g2.dispose();
    }

    private static Color innerColor(Component c) {
        if (c instanceof JScrollPane sp && sp.getViewport() != null) {
            Component view = sp.getViewport().getView();
            if (view != null && view.isOpaque()) return view.getBackground();
            return sp.getViewport().getBackground();
        }
        return c.getBackground();
    }

    private static Color outsideColor(Component c) {
        Container p = c.getParent();
        while (p != null) {
            if (p.isOpaque() || p.getParent() == null) return p.getBackground();
            p = p.getParent();
        }
        return Theme.BG;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        int i = margin + thickness + 1;
        return new Insets(i, i, i, i);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        int i = margin + thickness + 1;
        insets.set(i, i, i, i);
        return insets;
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}

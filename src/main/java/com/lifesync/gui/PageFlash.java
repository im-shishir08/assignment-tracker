package com.lifesync.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Glass-pane overlay that briefly washes the content area when the page changes,
 * so the new page gently fades in. Never takes mouse input.
 */
final class PageFlash extends JComponent {

    private static final int DURATION_MS = 260;

    private final JComponent target;
    private final Timer timer;
    private long start;
    private float alpha;

    PageFlash(JRootPane root, JComponent target) {
        this.target = target;
        setOpaque(false);
        root.setGlassPane(this);
        timer = new Timer(15, e -> step());
    }

    void play() {
        if (!target.isShowing()) return;
        start = System.currentTimeMillis();
        alpha = 1f;
        setVisible(true);
        repaint();
        timer.restart();
    }

    private void step() {
        float t = Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION_MS);
        alpha = 1f - UiEffects.ease(t);
        if (t >= 1f) {
            timer.stop();
            setVisible(false);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (alpha <= 0f) return;
        Rectangle r = SwingUtilities.convertRectangle(
                target.getParent(), target.getBounds(), this);

        // Page colour wash (fade-in) with a faint accent tint on top: the "flash".
        Color bg = Theme.BG;
        g.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), Math.round(200 * alpha)));
        g.fillRect(r.x, r.y, r.width, r.height);
        Color a = Theme.ACCENT;
        g.setColor(new Color(a.getRed(), a.getGreen(), a.getBlue(), Math.round(16 * alpha)));
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    public boolean contains(int x, int y) {
        return false; // let every click and hover pass straight through
    }
}

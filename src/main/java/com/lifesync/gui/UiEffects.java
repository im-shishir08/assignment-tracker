package com.lifesync.gui;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.ContainerEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.table.JTableHeader;
import javax.swing.JPanel;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JScrollBar;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.text.JTextComponent;
import javax.swing.plaf.basic.BasicArrowButton;

/**
 * App-wide, automatic UI polish — no panel code needs to change:
 *  - every content box (a white card on the grey page) gets slightly rounded corners
 *  - the box under the mouse (card, section, table, text area) lifts: soft shadow + accent outline
 *  - every button gets a left-to-right fill sweep on hover
 */
public final class UiEffects {

    /** Put on a component (e.g. sidebar, top bar) to keep it out of box styling. */
    public static final String SKIP = "fx.skip";

    static final String PROGRESS = "fx.p";
    private static final String BOX = "fx.box";
    private static final String BOX_BG = "fx.bg";
    private static final String BUTTON = "fx.btn";

    private static final int SHADOW = 5;

    private static boolean installed;

    private static final Map<JComponent, Float> targets = new WeakHashMap<>();
    private static final Timer ticker = new Timer(15, e -> tick());

    private static JComponent hoveredBox;
    private static JButton hoveredButton;

    private UiEffects() {}

    public static void install() {
        if (installed) return;
        installed = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event instanceof ContainerEvent ce && ce.getID() == ContainerEvent.COMPONENT_ADDED) {
                decorate(ce.getChild());
            } else if (event instanceof MouseEvent me) {
                onMouse(me);
                if (me.getID() == MouseEvent.MOUSE_PRESSED) onPress(me);
            } else if (event instanceof KeyEvent ke && ke.getID() == KeyEvent.KEY_PRESSED
                    && ke.getKeyCode() == KeyEvent.VK_ESCAPE
                    && ke.getComponent() instanceof JTextField
                    && SwingUtilities.getWindowAncestor(ke.getComponent()) instanceof JFrame) {
                // Esc in a search/text field on the main window lets go of it.
                KeyboardFocusManager.getCurrentKeyboardFocusManager().clearFocusOwner();
            }
        }, AWTEvent.CONTAINER_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
    }

    // ==================== Decoration ====================

    private static void decorate(Component c) {
        if (c instanceof JButton b) decorateButton(b);
        if (c instanceof JPanel p) decorateBox(p);
        if (c instanceof JScrollPane sp) decorateScrollBox(sp);
        if (c instanceof Container ct) {
            for (Component child : ct.getComponents()) decorate(child);
        }
    }

    private static void decorateButton(JButton b) {
        if (b.getClientProperty(BUTTON) != null) return;
        if (b instanceof BasicArrowButton) return;
        if (SwingUtilities.getAncestorOfClass(JScrollBar.class, b) != null) return;
        if (SwingUtilities.getAncestorOfClass(JTable.class, b) != null) return;

        b.putClientProperty(BUTTON, Boolean.TRUE);
        b.setBorder(new SweepBorder(b.getBorder(), b.isBorderPainted()));
        b.setBorderPainted(true);
    }

    private static void decorateBox(JPanel p) {
        if (p.getClientProperty(BOX) != null) return;
        if (!p.isOpaque() || !Theme.SURFACE.equals(p.getBackground())) return;
        if (skipped(p)) return;

        Color behind = opaqueAncestorBackground(p);
        if (behind == null) return;              // not attached yet; checked again when it is
        if (behind.equals(p.getBackground())) return;

        p.putClientProperty(BOX, Boolean.TRUE);
        p.putClientProperty(BOX_BG, p.getBackground());
        p.setBorder(boxBorder(p.getBorder()));
    }

    /** A scroll pane showing content (table, list, text) is a box; a page-scrolling one is not. */
    private static void decorateScrollBox(JScrollPane sp) {
        if (sp.getClientProperty(BOX) != null) return;
        if (skipped(sp)) return;
        Component view = sp.getViewport() == null ? null : sp.getViewport().getView();
        if (!(view instanceof JTable || view instanceof JList || view instanceof JTextComponent)) return;
        if (!hasRoundedBorder(sp.getBorder())) return;

        sp.putClientProperty(BOX, Boolean.TRUE);
        sp.setBorder(boxBorder(sp.getBorder()));
    }

    /** Outer rounded outline (with shadow room) + whatever padding the box already had. */
    private static Border boxBorder(Border current) {
        if (current instanceof RoundedBorder rb) return rb.asBox(SHADOW);
        if (current instanceof CompoundBorder cb && cb.getOutsideBorder() instanceof RoundedBorder rb) {
            return new CompoundBorder(rb.asBox(SHADOW), cb.getInsideBorder());
        }
        Border inner = current != null ? current : BorderFactory.createEmptyBorder();
        return new CompoundBorder(new RoundedBorder(Theme.BORDER, 1, SHADOW), inner);
    }

    private static boolean skipped(Component c) {
        for (Component x = c; x != null; x = x.getParent()) {
            if (x instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty(SKIP))) return true;
            if (x instanceof JPopupMenu) return true;
        }
        return false;
    }

    private static Color opaqueAncestorBackground(Component c) {
        for (Container p = c.getParent(); p != null; p = p.getParent()) {
            if (p.isOpaque()) return p.getBackground();
        }
        return null;
    }

    private static boolean hasRoundedBorder(Border b) {
        if (b instanceof RoundedBorder) return true;
        if (b instanceof CompoundBorder cb) {
            return hasRoundedBorder(cb.getOutsideBorder()) || hasRoundedBorder(cb.getInsideBorder());
        }
        return false;
    }

    // ==================== Hover tracking ====================

    private static void onMouse(MouseEvent e) {
        int id = e.getID();
        if (id != MouseEvent.MOUSE_MOVED && id != MouseEvent.MOUSE_ENTERED
                && id != MouseEvent.MOUSE_EXITED && id != MouseEvent.MOUSE_DRAGGED) {
            return;
        }

        // Events go to whichever component listens for the mouse (often the window itself),
        // so look up the component that is really under the pointer.
        Component src = e.getComponent();
        Component under = null;
        Component root = SwingUtilities.getRoot(src);
        if (root != null) {
            Point p = SwingUtilities.convertPoint(src, e.getPoint(), root);
            if (p.x >= 0 && p.y >= 0 && p.x < root.getWidth() && p.y < root.getHeight()) {
                under = SwingUtilities.getDeepestComponentAt(root, p.x, p.y);
            }
        }

        setHoveredBox(innermostBox(under));
        setHoveredButton(under == null ? null
                : under instanceof JButton jb ? jb
                : (JButton) SwingUtilities.getAncestorOfClass(JButton.class, under));
    }

    // ==================== Click on empty space ====================

    /**
     * A click on empty space (page background, a card, a label, the blank area under a table's rows)
     * clears table row selection and takes focus off text fields in that window.
     * Clicks on buttons, inputs, lists, menus etc. are left alone so Edit/Delete keep working.
     */
    private static void onPress(MouseEvent e) {
        if (!SwingUtilities.isLeftMouseButton(e)) return;
        Component src = e.getComponent();
        Window window = src instanceof Window w ? w : SwingUtilities.getWindowAncestor(src);
        if (window == null) return;

        Point p = SwingUtilities.convertPoint(src, e.getPoint(), window);
        Component target = SwingUtilities.getDeepestComponentAt(window, p.x, p.y);
        if (target == null || isInteractive(target)) return;

        clearTableSelections(window);

        Component focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focused instanceof JTextComponent || focused instanceof JTable) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().clearFocusOwner();
        }
    }

    private static boolean isInteractive(Component c) {
        for (Component x = c; x != null; x = x.getParent()) {
            if (x instanceof AbstractButton || x instanceof JTextComponent || x instanceof JTable
                    || x instanceof JTableHeader || x instanceof JComboBox || x instanceof JList
                    || x instanceof JSpinner || x instanceof JSlider || x instanceof JScrollBar
                    || x instanceof JPopupMenu || x instanceof JTabbedPane || x instanceof JTree) {
                return true;
            }
            if (x instanceof Window) break;
        }
        return false;
    }

    private static void clearTableSelections(Container c) {
        for (Component child : c.getComponents()) {
            if (child instanceof JTable t) {
                if (t.isEditing()) t.getCellEditor().stopCellEditing();
                t.clearSelection();
            }
            if (child instanceof Container ct) clearTableSelections(ct);
        }
    }

    private static JComponent innermostBox(Component c) {
        for (Component x = c; x != null; x = x.getParent()) {
            if (x instanceof JComponent jc && jc.getClientProperty(BOX) != null) return jc;
        }
        return null;
    }

    private static void setHoveredBox(JComponent box) {
        if (box == hoveredBox) return;
        if (hoveredBox != null) animate(hoveredBox, 0f);
        hoveredBox = box;
        if (box != null) animate(box, 1f);
    }

    private static void setHoveredButton(JButton b) {
        if (b != null && (b.getClientProperty(BUTTON) == null || !b.isEnabled())) b = null;
        if (b == hoveredButton) return;
        if (hoveredButton != null) animate(hoveredButton, 0f);
        hoveredButton = b;
        if (b != null) animate(b, 1f);
    }

    // ==================== Animation ====================

    private static void animate(JComponent c, float target) {
        targets.put(c, target);
        if (!ticker.isRunning()) ticker.start();
    }

    private static void tick() {
        List<JComponent> done = new ArrayList<>();
        for (Iterator<Map.Entry<JComponent, Float>> it = targets.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<JComponent, Float> en = it.next();
            JComponent c = en.getKey();
            float target = en.getValue();
            float p = progress(c);
            float step = c instanceof JButton ? 0.09f : 0.12f;
            p = target > p ? Math.min(target, p + step) : Math.max(target, p - step);
            c.putClientProperty(PROGRESS, p);

            Object bg = c.getClientProperty(BOX_BG);
            if (bg instanceof Color base) {
                c.setBackground(mix(base, Theme.HOVER, ease(p)));
            }
            c.repaint();
            if (p == target) done.add(c);
        }
        for (JComponent c : done) targets.remove(c);
        if (targets.isEmpty()) ticker.stop();
    }

    static float progress(Component c) {
        if (c instanceof JComponent jc && jc.getClientProperty(PROGRESS) instanceof Float f) return f;
        return 0f;
    }

    static float ease(float t) {
        return 1f - (1f - t) * (1f - t) * (1f - t); // ease-out cubic
    }

    static Color mix(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    // ==================== Button sweep ====================

    /** Wraps a button's own border and paints a left-to-right fill on hover. */
    static final class SweepBorder implements Border {

        private final Border inner;
        private final boolean paintInner;

        SweepBorder(Border inner, boolean paintInner) {
            this.inner = inner;
            this.paintInner = paintInner;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            if (paintInner && inner != null) inner.paintBorder(c, g, x, y, w, h);

            float p = ease(progress(c));
            if (p <= 0f) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.clip(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, 10, 10));
            g2.setColor(sweepColor((AbstractButton) c));
            g2.fillRect(x, y, Math.round(w * p), h);
            g2.dispose();
        }

        private static Color sweepColor(AbstractButton b) {
            Color bg = b.getBackground();
            boolean plain = !b.isContentAreaFilled() || bg == null
                    || "borderless".equals(b.getClientProperty("JButton.buttonType"))
                    || "toolBarButton".equals(b.getClientProperty("JButton.buttonType"))
                    || near(bg, Theme.SURFACE) || near(bg, Theme.BG) || near(bg, Theme.SURFACE_ALT)
                    || near(bg, javax.swing.UIManager.getColor("Button.background"));
            if (plain) return alpha(Theme.ACCENT, Theme.isDark() ? 40 : 30);
            return alpha(b.getForeground(), 46);
        }

        private static boolean near(Color a, Color b) {
            if (a == null || b == null) return false;
            return Math.abs(a.getRed() - b.getRed()) + Math.abs(a.getGreen() - b.getGreen())
                    + Math.abs(a.getBlue() - b.getBlue()) < 24;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return inner == null ? new Insets(0, 0, 0, 0) : inner.getBorderInsets(c);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}

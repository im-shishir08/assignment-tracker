package com.lifesync.gui;


import java.awt.Component;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

/** A JTable with centred cell and header text. Hover is handled by the surrounding box. */
public class HoverTable extends JTable {

    public HoverTable() {
        super();

    }

    public HoverTable(TableModel model) {
        super(model);

    }

    public HoverTable(Object[][] rows, Object[] columns) {
        super(rows, columns);

    }

    /**
     * Click a selected row again to unselect it; click empty space in the table to clear.
     * Double-click still works: the second click re-selects the row before its handler runs.
     */
    @Override
    protected void processMouseEvent(MouseEvent e) {
        boolean plainPress = e.getID() == MouseEvent.MOUSE_PRESSED
                && SwingUtilities.isLeftMouseButton(e)
                && e.getClickCount() == 1
                && !e.isControlDown() && !e.isShiftDown() && !e.isMetaDown();

        int row = rowAtPoint(e.getPoint());
        boolean wasOnlySelected = row >= 0 && isRowSelected(row) && getSelectedRowCount() == 1;

        super.processMouseEvent(e);

        if (plainPress) {
            if (row < 0) {
                clearSelection();
            } else if (wasOnlySelected) {
                if (isEditing()) getCellEditor().cancelCellEditing();
                clearSelection();
            }
        }
    }

    /** Centre every cell's text. */
    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        if (c instanceof JLabel label) {
            label.setHorizontalAlignment(SwingConstants.CENTER);
        }
        return c;
    }

    /** Centre the column headers too, after the panel has finished configuring the table. */
    @Override
    public void addNotify() {
        super.addNotify();
        JTableHeader header = getTableHeader();
        if (header != null && !(header.getDefaultRenderer() instanceof CenteredHeader)) {
            header.setDefaultRenderer(new CenteredHeader(header.getDefaultRenderer()));
        }
        for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
            TableColumn col = getColumnModel().getColumn(i);
            if (col.getHeaderRenderer() != null && !(col.getHeaderRenderer() instanceof CenteredHeader)) {
                col.setHeaderRenderer(new CenteredHeader(col.getHeaderRenderer()));
            }
        }
    }

    private static final class CenteredHeader implements TableCellRenderer {
        private final TableCellRenderer base;

        CenteredHeader(TableCellRenderer base) {
            this.base = base;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            Component c = base.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (c instanceof JLabel label) label.setHorizontalAlignment(SwingConstants.CENTER);
            return c;
        }
    }

}

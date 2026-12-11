
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JDialog;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.CustomList;
import com.lifesync.model.ListItem;
import com.lifesync.model.Note;
import com.lifesync.service.ListService;
import com.lifesync.service.NoteService;

public class NotesListPanel extends JPanel {

    private final NoteService noteService = new NoteService();
    private final ListService listService = new ListService();

    private JTable notesTable;
    private JTable itemsTable;

    private DefaultTableModel notesModel;
    private DefaultTableModel itemsModel;

    private JTextField searchField;
    private JComboBox<CustomList> listsCombo;

    private boolean updatingItemsTable = false;

    private final Color backgroundColor = Theme.BG;
    private final Color panelColor = Theme.SURFACE;
    private final Color textColor = Theme.TEXT;
    private final Color accentColor = Theme.ACCENT;
    private final Color mutedColor = Theme.MUTED;
    private final Color gridColor = Theme.BORDER;
    private final Color selectionColor = Theme.SELECTION;

    public NotesListPanel() {
        setLayout(new BorderLayout());
        setBackground(backgroundColor);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(backgroundColor);
        tabs.setForeground(textColor);
        tabs.setFont(Theme.font(Font.BOLD, 13));

        tabs.addTab("Notes", createNotesPanel());
        tabs.addTab("Lists", createListsPanel());

        add(tabs, BorderLayout.CENTER);

        refreshNotes();
        refreshLists();
    }

    // ================= NOTES TAB =================

    private JPanel createNotesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(backgroundColor);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JLabel heading = createHeading("My Notes");

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(220, 35));
        searchField.setToolTipText(
            "Search notes by title, content or category"
        );
        styleInput(searchField);

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        searchPanel.setOpaque(false);

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        topPanel.add(heading, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);

        notesModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Category", "Pinned"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        notesTable = new HoverTable(notesModel);
        styleTable(notesTable);

        notesTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        notesTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        notesTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        notesTable.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(notesTable);
        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        buttons.setOpaque(false);

        JButton addButton = createButton("Add Note");
        JButton editButton = createButton("Edit Note");
        JButton deleteButton = createButton("Delete Note");
        JButton pinButton = createButton("Pin / Unpin");
        JButton readButton = createButton("Read Content");

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(pinButton);
        buttons.add(readButton);

        panel.add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> showNoteDialog(null));
        editButton.addActionListener(e -> editSelectedNote());
        deleteButton.addActionListener(e -> deleteSelectedNote());
        pinButton.addActionListener(e -> togglePin());
        readButton.addActionListener(e -> readSelectedNote());

        searchButton.addActionListener(e -> searchNotes());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshNotes();
        });

        searchField.addActionListener(e -> searchNotes());

        return panel;
    }

    private void showNoteDialog(Note existingNote) {
        JTextField titleField = new JTextField(25);
        JTextField categoryField = new JTextField("General", 25);

        JTextArea contentArea = new JTextArea(16, 48);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        styleTextArea(contentArea);
        contentArea.setFont(Theme.font(Font.PLAIN, 14));
        contentArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JCheckBox pinnedCheckBox = new JCheckBox("Pin this note");
        pinnedCheckBox.setOpaque(false);
        pinnedCheckBox.setForeground(textColor);
        pinnedCheckBox.setFont(Theme.font(Font.PLAIN, 13));

        if (existingNote != null) {
            titleField.setText(existingNote.getTitle());
            categoryField.setText(existingNote.getCategory());
            contentArea.setText(existingNote.getContent());
            pinnedCheckBox.setSelected(existingNote.isPinned());
        }

        styleInput(titleField);
        styleInput(categoryField);

        // Title + category on top, a large writing area below (like a normal notes app)
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 6));
        fields.setOpaque(false);
        fields.add(createLabel("Title"));
        fields.add(createLabel("Category"));
        fields.add(titleField);
        fields.add(categoryField);

        JScrollPane contentScroll = new JScrollPane(contentArea);
        styleScrollPane(contentScroll);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 6));
        contentPanel.setOpaque(false);
        contentPanel.add(createLabel("Content"), BorderLayout.NORTH);
        contentPanel.add(contentScroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new BorderLayout(0, 14));
        form.setBackground(panelColor);
        form.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        form.setPreferredSize(new Dimension(640, 520));
        form.add(fields, BorderLayout.NORTH);
        form.add(contentPanel, BorderLayout.CENTER);
        form.add(pinnedCheckBox, BorderLayout.SOUTH);

        int result = showResizableDialog(
            form,
            existingNote == null ? "Add Note" : "Edit Note",
            titleField
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Note note = new Note(
                titleField.getText().trim(),
                contentArea.getText(),
                categoryField.getText().trim(),
                pinnedCheckBox.isSelected()
            );

            if (existingNote == null) {
                noteService.addNote(note);
            } else {
                note.setId(existingNote.getId());
                noteService.updateNote(note);
            }

            refreshNotes();

        } catch (IllegalArgumentException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void editSelectedNote() {
        Note note = getSelectedNote();

        if (note == null) {
            showError("Please select a note first.");
            return;
        }

        showNoteDialog(note);
    }

    private void deleteSelectedNote() {
        Note note = getSelectedNote();

        if (note == null) {
            showError("Please select a note first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete \"" + note.getTitle() + "\"?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                noteService.deleteNote(note.getId());
                refreshNotes();
            } catch (SQLException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void togglePin() {
        Note note = getSelectedNote();

        if (note == null) {
            showError("Please select a note first.");
            return;
        }

        note.setPinned(!note.isPinned());

        try {
            noteService.updateNote(note);
            refreshNotes();
        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private Note getSelectedNote() {
        int viewRow = notesTable.getSelectedRow();

        if (viewRow == -1) {
            return null;
        }

        int row = notesTable.convertRowIndexToModel(viewRow);
        int id = (int) notesModel.getValueAt(row, 0);

        try {
            return noteService.getAllNotes()
                .stream()
                .filter(note -> note.getId() == id)
                .findFirst()
                .orElse(null);

        } catch (SQLException ex) {
            showError(ex.getMessage());
            return null;
        }
    }

    private void refreshNotes() {
        if (notesModel == null) {
            return;
        }

        try {
            notesModel.setRowCount(0);

            List<Note> notes = noteService.getAllNotes();

            for (Note note : notes) {
                notesModel.addRow(new Object[]{
                    note.getId(),
                    note.getTitle(),
                    note.getCategory(),
                    note.isPinned() ? "Yes" : "No"
                });
            }

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void searchNotes() {
        if (searchField == null || notesModel == null) {
            return;
        }

        String keyword = searchField.getText()
            .trim()
            .toLowerCase();

        try {
            notesModel.setRowCount(0);

            for (Note note : noteService.getAllNotes()) {
                String title = note.getTitle() == null
                    ? "" : note.getTitle().toLowerCase();

                String content = note.getContent() == null
                    ? "" : note.getContent().toLowerCase();

                String category = note.getCategory() == null
                    ? "" : note.getCategory().toLowerCase();

                if (title.contains(keyword)
                        || content.contains(keyword)
                        || category.contains(keyword)) {

                    notesModel.addRow(new Object[]{
                        note.getId(),
                        note.getTitle(),
                        note.getCategory(),
                        note.isPinned() ? "Yes" : "No"
                    });
                }
            }

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    // ================= LISTS TAB =================

    private JPanel createListsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(backgroundColor);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = createHeading("My Lists");

        listsCombo = new JComboBox<>();
        listsCombo.setBackground(panelColor);
        listsCombo.setForeground(textColor);
        listsCombo.setFont(Theme.font(Font.PLAIN, 13));
        listsCombo.setPreferredSize(new Dimension(180, 32));

        JButton addListButton = createButton("Create List");
        JButton deleteListButton = createButton("Delete List");
        JButton refreshButton = createButton("Refresh");

        JPanel topPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        topPanel.setOpaque(false);

        topPanel.add(heading);
        topPanel.add(listsCombo);
        topPanel.add(addListButton);
        topPanel.add(deleteListButton);
        topPanel.add(refreshButton);

        panel.add(topPanel, BorderLayout.NORTH);

        itemsModel = new DefaultTableModel(
            new String[]{"ID", "Item", "Completed"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 2) {
                    return Boolean.class;
                }
                return String.class;
            }
        };

        itemsTable = new HoverTable(itemsModel);
        styleTable(itemsTable);

        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(350);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        itemsModel.addTableModelListener(e -> {
            if (updatingItemsTable) {
                return;
            }

            if (e.getType() == TableModelEvent.UPDATE
                    && e.getColumn() == 2) {

                int row = e.getFirstRow();

                if (row >= 0 && row < itemsModel.getRowCount()) {
                    int id = (int) itemsModel.getValueAt(row, 0);
                    boolean completed =
                        (boolean) itemsModel.getValueAt(row, 2);

                    try {
                        listService.toggleItem(id, completed);
                    } catch (SQLException ex) {
                        showError(ex.getMessage());
                        refreshItems();
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemsTable);
        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        bottomPanel.setOpaque(false);

        JButton addItemButton = createButton("Add Item");
        JButton deleteItemButton = createButton("Delete Item");

        bottomPanel.add(addItemButton);
        bottomPanel.add(deleteItemButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        addListButton.addActionListener(e -> addList());
        deleteListButton.addActionListener(e -> deleteList());
        refreshButton.addActionListener(e -> refreshLists());

        addItemButton.addActionListener(e -> addItem());
        deleteItemButton.addActionListener(e -> deleteItem());

        listsCombo.addActionListener(e -> refreshItems());

        return panel;
    }

    private void addList() {
        JTextField nameField = new JTextField(20);
        styleInput(nameField);

        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.setBackground(panelColor);
        form.add(createLabel("List Name:"));
        form.add(nameField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Create List",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            listService.addList(nameField.getText().trim());
            refreshLists();
        } catch (IllegalArgumentException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteList() {
        CustomList selected =
            (CustomList) listsCombo.getSelectedItem();

        if (selected == null) {
            showError("Please select a list first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete list \"" + selected.getName()
                + "\" and its items?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                listService.deleteList(selected.getId());
                refreshLists();
            } catch (SQLException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void addItem() {
        CustomList selected =
            (CustomList) listsCombo.getSelectedItem();

        if (selected == null) {
            showError("Create or select a list first.");
            return;
        }

        JTextField itemField = new JTextField(36);
        styleInput(itemField);
        itemField.setFont(Theme.font(Font.PLAIN, 14));

        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.setBackground(panelColor);
        form.setPreferredSize(new Dimension(460, 70));
        form.add(createLabel("Item"), BorderLayout.NORTH);
        form.add(itemField, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add List Item",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            listService.addItem(
                selected.getId(),
                itemField.getText().trim()
            );
            refreshItems();

        } catch (IllegalArgumentException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteItem() {
        int viewRow = itemsTable.getSelectedRow();

        if (viewRow == -1) {
            showError("Please select an item first.");
            return;
        }

        int row = itemsTable.convertRowIndexToModel(viewRow);
        int id = (int) itemsModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this item?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                listService.deleteItem(id);
                refreshItems();
            } catch (SQLException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void refreshLists() {
        if (listsCombo == null) {
            return;
        }

        try {
            listsCombo.removeAllItems();

            List<CustomList> lists = listService.getAllLists();

            for (CustomList list : lists) {
                listsCombo.addItem(list);
            }

            refreshItems();

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshItems() {
        if (itemsModel == null || listsCombo == null) {
            return;
        }

        updatingItemsTable = true;

        try {
            itemsModel.setRowCount(0);

            CustomList selected =
                (CustomList) listsCombo.getSelectedItem();

            if (selected == null) {
                return;
            }

            List<ListItem> items =
                listService.getItems(selected.getId());

            for (ListItem item : items) {
                itemsModel.addRow(new Object[]{
                    item.getId(),
                    item.getItemText(),
                    item.isCompleted()
                });
            }

        } catch (SQLException ex) {
            showError(ex.getMessage());
        } finally {
            updatingItemsTable = false;
        }
    }

    // ================= COMMON METHODS =================

    private JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(textColor);
        label.setFont(Theme.font(Font.BOLD, 22));
        return label;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(textColor);
        label.setFont(Theme.font(Font.PLAIN, 13));
        return label;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setBackground(panelColor);
        button.setForeground(accentColor);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setFocusPainted(false);

        button.setBorder(BorderFactory.createCompoundBorder(
            RoundedBorder.of(gridColor),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    /** OK/Cancel dialog that can be resized, so long notes have room. */
    private int showResizableDialog(JComponent content, String title, JComponent focus) {
        JOptionPane pane = new JOptionPane(
            content,
            JOptionPane.PLAIN_MESSAGE,
            JOptionPane.OK_CANCEL_OPTION
        );
        JDialog dialog = pane.createDialog(this, title);
        dialog.setResizable(true);
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                focus.requestFocusInWindow();
            }
        });
        dialog.setVisible(true);
        dialog.dispose();

        Object value = pane.getValue();
        return value instanceof Integer i ? i : JOptionPane.CLOSED_OPTION;
    }

    private void styleInput(JTextField field) {
        field.setBackground(panelColor);
        field.setForeground(textColor);
        field.setCaretColor(accentColor);
        field.setFont(Theme.font(Font.PLAIN, 13));

        field.setBorder(BorderFactory.createCompoundBorder(
            RoundedBorder.of(gridColor),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private void styleTextArea(JTextArea area) {
        area.setBackground(panelColor);
        area.setForeground(textColor);
        area.setCaretColor(accentColor);
        area.setFont(Theme.font(Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private void styleTable(JTable table) {
        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(gridColor);
        table.setSelectionBackground(selectionColor);
        table.setSelectionForeground(textColor);
        table.setRowHeight(35);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setBackground(
            Theme.SURFACE_ALT
        );
        table.getTableHeader().setForeground(accentColor);
        table.getTableHeader().setFont(
            Theme.font(Font.BOLD, 13)
        );
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getViewport().setBackground(panelColor);
        scrollPane.setBackground(panelColor);
        scrollPane.setBorder(
            RoundedBorder.of(gridColor)
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message == null
                ? "An unexpected error occurred."
                : message,
            "LifeSync",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public void refreshData() {
        refreshNotes();
        refreshLists();
    }

    private void readSelectedNote() {
        Note note = getSelectedNote();

        if (note == null) {
            showError("Please select a note first.");
            return;
        }

        JTextArea contentArea = new JTextArea(
            note.getContent() == null ? "" : note.getContent()
        );

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setFont(Theme.font(Font.PLAIN, 15));
        styleTextArea(contentArea);
        contentArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(contentArea);
        styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(550, 400));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            note.getTitle(),
            JOptionPane.PLAIN_MESSAGE
        );
    }
}

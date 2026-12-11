
package com.lifesync.model;

public class ListItem {
    private int id;
    private int listId;
    private String itemText;
    private boolean completed;

    public ListItem(int listId, String itemText) {
        this.listId = listId;
        this.itemText = itemText;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getListId() { return listId; }
    public void setListId(int listId) { this.listId = listId; }

    public String getItemText() { return itemText; }
    public void setItemText(String itemText) { this.itemText = itemText; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}

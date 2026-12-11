
package com.lifesync.service;

import java.sql.SQLException;
import java.util.List;

import com.lifesync.model.CustomList;
import com.lifesync.model.ListItem;
import com.lifesync.repository.ListRepository;

public class ListService {

    private final ListRepository repository = new ListRepository();

    public void addList(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("List name is required.");
        }

        repository.saveList(new CustomList(name.trim()));
    }

    public List<CustomList> getAllLists() throws SQLException {
        return repository.findAllLists();
    }

    public void deleteList(int id) throws SQLException {
        repository.deleteList(id);
    }

    public void addItem(int listId, String text) throws SQLException {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Item text is required.");
        }

        repository.saveItem(new ListItem(listId, text.trim()));
    }

    public List<ListItem> getItems(int listId) throws SQLException {
        return repository.findItems(listId);
    }

    public void toggleItem(int id, boolean completed) throws SQLException {
        repository.toggleItem(id, completed);
    }

    public void deleteItem(int id) throws SQLException {
        repository.deleteItem(id);
    }
}

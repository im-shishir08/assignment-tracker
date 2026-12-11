
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.CustomList;
import com.lifesync.model.ListItem;

public class ListRepository {

    public void saveList(CustomList list) throws SQLException {
        String sql = "INSERT INTO custom_lists (name) VALUES (?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, list.getName());
            ps.executeUpdate();
        }
    }

    public List<CustomList> findAllLists() throws SQLException {
        List<CustomList> lists = new ArrayList<>();

        String sql = "SELECT * FROM custom_lists ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CustomList list = new CustomList(rs.getString("name"));
                list.setId(rs.getInt("id"));
                list.setCreatedAt(rs.getString("created_at"));
                lists.add(list);
            }
        }

        return lists;
    }

    public void deleteList(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            // Delete child items first, so existing data is handled
            // even if SQLite foreign-key enforcement is not enabled.
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM list_items WHERE list_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM custom_lists WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    public void saveItem(ListItem item) throws SQLException {
        String sql = """
            INSERT INTO list_items (list_id, item_text)
            VALUES (?, ?)
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getListId());
            ps.setString(2, item.getItemText());
            ps.executeUpdate();
        }
    }

    public List<ListItem> findItems(int listId) throws SQLException {
        List<ListItem> items = new ArrayList<>();

        String sql = """
            SELECT * FROM list_items
            WHERE list_id = ?
            ORDER BY completed ASC, id DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, listId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ListItem item = new ListItem(
                        rs.getInt("list_id"),
                        rs.getString("item_text")
                    );

                    item.setId(rs.getInt("id"));
                    item.setCompleted(rs.getInt("completed") == 1);

                    items.add(item);
                }
            }
        }

        return items;
    }

    public void toggleItem(int id, boolean completed) throws SQLException {
        String sql = "UPDATE list_items SET completed = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, completed ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void deleteItem(int id) throws SQLException {
        String sql = "DELETE FROM list_items WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

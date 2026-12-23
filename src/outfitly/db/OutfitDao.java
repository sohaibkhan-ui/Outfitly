package outfitly.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;

/** Reads and writes the outfits table and the outfit_items table (which pieces make up each outfit). */
public final class OutfitDao {
    private final Database db;

    public OutfitDao(Database db) { this.db = db; }

    /** The owner's outfits, newest first. lookup turns a stored item id back into the ClothingItem object. */
    public List<Outfit> findAll(String owner, Function<String, ClothingItem> lookup) {
        List<String[]> headers = new ArrayList<>();
        String sql = "SELECT id, name, occasion, is_favorite, worn_count, created_at FROM outfits"
                + " WHERE owner_email = ? ORDER BY rowid DESC";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    headers.add(new String[]{rs.getString("id"), rs.getString("name"), rs.getString("occasion"),
                            String.valueOf(rs.getInt("is_favorite")), String.valueOf(rs.getInt("worn_count")),
                            rs.getString("created_at")});
                }
            }
            List<Outfit> outfits = new ArrayList<>();
            for (String[] h : headers) {
                List<ClothingItem> items = new ArrayList<>();
                for (String itemId : itemIds(h[0])) {
                    ClothingItem item = lookup.apply(itemId);
                    if (item != null) items.add(item);
                }
                if (items.isEmpty()) continue;
                outfits.add(new Outfit(h[0], h[1], h[2], items, "1".equals(h[3]),
                        Integer.parseInt(h[4]), LocalDateTime.parse(h[5])));
            }
            return outfits;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load your outfits.", e);
        }
    }

    private List<String> itemIds(String outfitId) throws SQLException {
        String sql = "SELECT item_id FROM outfit_items WHERE outfit_id = ? ORDER BY position";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, outfitId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> ids = new ArrayList<>();
                while (rs.next()) ids.add(rs.getString("item_id"));
                return ids;
            }
        }
    }

    /** Saves the outfit and its pieces together in one transaction. */
    public void insert(String owner, Outfit o) {
        db.transaction(c -> {
            String sql = "INSERT INTO outfits (id, owner_email, name, occasion, is_favorite, worn_count, created_at)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, o.getId());
                ps.setString(2, owner);
                ps.setString(3, o.getName());
                ps.setString(4, o.getOccasion());
                ps.setInt(5, o.isFavorite() ? 1 : 0);
                ps.setInt(6, o.getWornCount());
                ps.setString(7, o.getCreatedAt().toString());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO outfit_items (outfit_id, item_id, position) VALUES (?, ?, ?)")) {
                int position = 0;
                for (ClothingItem item : o.getItems()) {
                    ps.setString(1, o.getId());
                    ps.setString(2, item.getId());
                    ps.setInt(3, position++);
                    ps.executeUpdate();
                }
            }
        });
    }

    /** Saves the favourite flag and worn counter. */
    public void update(Outfit o) {
        String sql = "UPDATE outfits SET name = ?, occasion = ?, is_favorite = ?, worn_count = ? WHERE id = ?";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, o.getName());
            ps.setString(2, o.getOccasion());
            ps.setInt(3, o.isFavorite() ? 1 : 0);
            ps.setInt(4, o.getWornCount());
            ps.setString(5, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the outfit.", e);
        }
    }

    /** Deletes the outfit; its pieces list and its planner days disappear too (ON DELETE CASCADE). */
    public void delete(String id) {
        try (PreparedStatement ps = db.connection().prepareStatement("DELETE FROM outfits WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the outfit.", e);
        }
    }
}

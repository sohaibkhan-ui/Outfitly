package outfitly.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import outfitly.model.ClothingItem;

/** Reads and writes the clothing_items table. Each row belongs to one account (owner_email). */
public final class ClothingDao {
    private final Database db;

    public ClothingDao(Database db) { this.db = db; }

    /** All of the owner's items, newest first. */
    public List<ClothingItem> findAll(String owner) {
        String sql = "SELECT id, name, category, color, season, occasion, image_path, notes, worn_count, is_favorite,"
                + " created_at FROM clothing_items WHERE owner_email = ? ORDER BY rowid DESC";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                List<ClothingItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ClothingItem(rs.getString("id"), rs.getString("name"), rs.getString("category"),
                            rs.getString("color"), rs.getString("season"), rs.getString("occasion"),
                            rs.getString("image_path"), rs.getString("notes"), rs.getInt("worn_count"),
                            rs.getInt("is_favorite") == 1, LocalDateTime.parse(rs.getString("created_at"))));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load your wardrobe.", e);
        }
    }

    public void insert(String owner, ClothingItem i) {
        String sql = "INSERT INTO clothing_items (id, owner_email, name, category, color, season, occasion,"
                + " image_path, notes, worn_count, is_favorite, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, i.getId());
            ps.setString(2, owner);
            ps.setString(3, i.getName());
            ps.setString(4, i.getCategory());
            ps.setString(5, i.getColor());
            ps.setString(6, i.getSeason());
            ps.setString(7, i.getOccasion());
            setPath(ps, 8, i.getImagePath());
            ps.setString(9, i.getNotes() == null ? "" : i.getNotes());
            ps.setInt(10, i.getWornCount());
            ps.setInt(11, i.isFavorite() ? 1 : 0);
            ps.setString(12, i.getCreatedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the clothing item.", e);
        }
    }

    /** Saves every editable field and the counters of an existing item. */
    public void update(ClothingItem i) {
        String sql = "UPDATE clothing_items SET name = ?, category = ?, color = ?, season = ?, occasion = ?,"
                + " image_path = ?, notes = ?, worn_count = ?, is_favorite = ? WHERE id = ?";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setString(2, i.getCategory());
            ps.setString(3, i.getColor());
            ps.setString(4, i.getSeason());
            ps.setString(5, i.getOccasion());
            setPath(ps, 6, i.getImagePath());
            ps.setString(7, i.getNotes() == null ? "" : i.getNotes());
            ps.setInt(8, i.getWornCount());
            ps.setInt(9, i.isFavorite() ? 1 : 0);
            ps.setString(10, i.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the clothing item.", e);
        }
    }

    /** Deletes the item. Its rows in outfit_items disappear too (ON DELETE CASCADE). */
    public void delete(String id) {
        try (PreparedStatement ps = db.connection().prepareStatement("DELETE FROM clothing_items WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the clothing item.", e);
        }
    }

    private static void setPath(PreparedStatement ps, int index, String path) throws SQLException {
        if (path == null || path.isEmpty()) ps.setNull(index, Types.VARCHAR);
        else ps.setString(index, path);
    }
}

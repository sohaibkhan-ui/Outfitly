package outfitly.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Reads and writes the planner table: which outfit is planned for which day. */
public final class PlannerDao {
    private final Database db;

    public PlannerDao(Database db) { this.db = db; }

    /** Day -> outfit id for everything the owner has planned. */
    public Map<LocalDate, String> findAll(String owner) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT plan_date, outfit_id FROM planner WHERE owner_email = ?")) {
            ps.setString(1, owner);
            try (ResultSet rs = ps.executeQuery()) {
                Map<LocalDate, String> plans = new HashMap<>();
                while (rs.next()) plans.put(LocalDate.parse(rs.getString("plan_date")), rs.getString("outfit_id"));
                return plans;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load your planner.", e);
        }
    }

    /** Plans the outfit for the day, replacing any outfit already planned for that day. */
    public void put(String owner, LocalDate day, String outfitId) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT OR REPLACE INTO planner (owner_email, plan_date, outfit_id) VALUES (?, ?, ?)")) {
            ps.setString(1, owner);
            ps.setString(2, day.toString());
            ps.setString(3, outfitId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save your planner.", e);
        }
    }

    public void remove(String owner, LocalDate day) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "DELETE FROM planner WHERE owner_email = ? AND plan_date = ?")) {
            ps.setString(1, owner);
            ps.setString(2, day.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save your planner.", e);
        }
    }
}

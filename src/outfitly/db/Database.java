package outfitly.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite database: opens the connection and creates the tables the first time.
 * Everything is stored in one file (outfitly.db), so there is no server to install.
 * Photos are not stored here; only their file paths are.
 */
public final class Database implements AutoCloseable {

    /** Default database file, created in the user's "Outfitly" folder the first time the app runs. */
    public static final String DEFAULT_FILE =
            java.nio.file.Paths.get(System.getProperty("user.home"), "Outfitly", "outfitly.db").toString();

    /** A piece of work to run inside one transaction. */
    public interface SqlTask { void run(Connection connection) throws SQLException; }

    private static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS users ("
            + " email TEXT PRIMARY KEY,"
            + " name TEXT NOT NULL,"
            + " salt TEXT NOT NULL,"
            + " password_hash TEXT NOT NULL,"
            + " city TEXT NOT NULL DEFAULT '',"
            + " favorite_colors TEXT NOT NULL DEFAULT '',"
            + " created_at TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS clothing_items ("
            + " id TEXT PRIMARY KEY,"
            + " owner_email TEXT NOT NULL REFERENCES users(email) ON DELETE CASCADE,"
            + " name TEXT NOT NULL,"
            + " category TEXT NOT NULL,"
            + " color TEXT NOT NULL,"
            + " season TEXT NOT NULL,"
            + " occasion TEXT NOT NULL,"
            + " image_path TEXT,"
            + " notes TEXT NOT NULL DEFAULT '',"
            + " worn_count INTEGER NOT NULL DEFAULT 0,"
            + " is_favorite INTEGER NOT NULL DEFAULT 0,"
            + " created_at TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS outfits ("
            + " id TEXT PRIMARY KEY,"
            + " owner_email TEXT NOT NULL REFERENCES users(email) ON DELETE CASCADE,"
            + " name TEXT NOT NULL,"
            + " occasion TEXT NOT NULL,"
            + " is_favorite INTEGER NOT NULL DEFAULT 0,"
            + " worn_count INTEGER NOT NULL DEFAULT 0,"
            + " created_at TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS outfit_items ("
            + " outfit_id TEXT NOT NULL REFERENCES outfits(id) ON DELETE CASCADE,"
            + " item_id TEXT NOT NULL REFERENCES clothing_items(id) ON DELETE CASCADE,"
            + " position INTEGER NOT NULL,"
            + " PRIMARY KEY (outfit_id, item_id))",

        "CREATE TABLE IF NOT EXISTS planner ("
            + " owner_email TEXT NOT NULL REFERENCES users(email) ON DELETE CASCADE,"
            + " plan_date TEXT NOT NULL,"
            + " outfit_id TEXT NOT NULL REFERENCES outfits(id) ON DELETE CASCADE,"
            + " PRIMARY KEY (owner_email, plan_date))",

        "CREATE TABLE IF NOT EXISTS settings ("
            + " key TEXT PRIMARY KEY,"
            + " value TEXT NOT NULL)"
    };

    private final Connection connection;

    private Database(Connection connection) { this.connection = connection; }

    /** Opens (and creates if needed) the database stored in the given file. */
    public static Database openFile(String path) throws SQLException {
        new java.io.File(path).getAbsoluteFile().getParentFile().mkdirs(); // SQLite cannot create folders
        return open("jdbc:sqlite:" + path);
    }

    /** A throw-away database that lives only in memory. Used by the unit tests. */
    public static Database openInMemory() throws SQLException { return open("jdbc:sqlite::memory:"); }

    private static Database open(String url) throws SQLException {
        Connection c;
        try {
            c = DriverManager.getConnection(url);
        } catch (SQLException e) {
            if ("08001".equals(e.getSQLState())) { // "no suitable driver"
                throw new SQLException("The SQLite driver was not found. Put sqlite-jdbc-3.41.2.2.jar in the "
                        + "project's lib folder and add it to the Build Path (see lib/README.txt).", e);
            }
            throw e;
        }
        Database db = new Database(c);
        try {
            db.initialise();
        } catch (SQLException e) {
            db.close();
            throw e;
        }
        return db;
    }

    private void initialise() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // makes ON DELETE CASCADE work (off by default in SQLite)
            for (String sql : SCHEMA) st.execute(sql);
        }
    }

    public Connection connection() { return connection; }

    /** Runs the task as one transaction: everything is saved together, or nothing is. */
    public void transaction(SqlTask task) {
        try {
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                task.run(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException("The database could not save your changes.", e);
        }
    }

    @Override public void close() {
        try {
            connection.close();
        } catch (SQLException ignored) { }
    }
}

package outfitly;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import outfitly.db.Database;
import outfitly.ui.AppFrame;
import outfitly.ui.Theme;

/** Entry point: right-click this file in Eclipse and choose Run As > Java Application. */
public class Main {
    public static void main(String[] args) {
        // smoother text rendering (must be set before any window is created)
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        final Database db;
        try {
            db = Database.openFile(Database.DEFAULT_FILE); // creates outfitly.db in the project folder on first run
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Outfitly could not open its database.\n\n" + e.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(db::close));

        // if a database operation ever fails, tell the user instead of failing silently
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Something went wrong:\n" + error.getMessage(), "Outfitly", JOptionPane.ERROR_MESSAGE));
        });

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new AppFrame(db).setVisible(true);
        });
    }
}

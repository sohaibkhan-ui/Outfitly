package outfitly.ui;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import outfitly.db.ClothingDao;
import outfitly.db.Database;
import outfitly.db.OutfitDao;
import outfitly.db.PlannerDao;
import outfitly.db.UserDao;
import outfitly.model.User;
import outfitly.service.AuthService;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/** The single application window. Switches between Login, Signup and the main shell. */
public class AppFrame extends JFrame implements Navigator {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final ClothingDao clothingDao;
    private final OutfitDao outfitDao;
    private final PlannerDao plannerDao;
    private final AuthService auth;

    // Each account has its own wardrobe, outfits and planner, so one person never sees another's clothes.
    private final Map<String, ClothingService> wardrobes = new HashMap<>();
    private final Map<String, OutfitService> outfitStores = new HashMap<>();
    private final Map<String, MainShell> shells = new HashMap<>();

    public AppFrame(Database db) {
        super("Outfitly - Smart Outfit Planner");
        this.auth = new AuthService(new UserDao(db));
        this.clothingDao = new ClothingDao(db);
        this.outfitDao = new OutfitDao(db);
        this.plannerDao = new PlannerDao(db);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        root.add(new LoginScreen(auth, this), "login");
        root.add(new SignupScreen(auth, this), "signup");
        setContentPane(root);

        // the app's gate: if someone was logged in when it was last closed, go straight to their Home
        User remembered = auth.restoreSession();
        if (remembered != null) showMain(remembered);
        else showLogin();
    }

    @Override public void showLogin() {
        auth.logout();
        cards.show(root, "login");
    }

    @Override public void showSignup() {
        cards.show(root, "signup");
    }

    @Override public void showMain(User user) {
        String key = user.getEmail();
        MainShell shell = shells.get(key);
        if (shell == null) {
            ClothingService clothing = wardrobes.computeIfAbsent(key, k -> new ClothingService(clothingDao, key));
            OutfitService outfits = outfitStores.computeIfAbsent(key, k -> new OutfitService(clothing, outfitDao, plannerDao, key));
            shell = new MainShell(user, clothing, outfits, this, auth::saveProfile);
            shells.put(key, shell);
            root.add(shell, "main-" + key);
        } else {
            shell.showHome();
        }
        cards.show(root, "main-" + key);
        root.revalidate();
        root.repaint();
    }
}

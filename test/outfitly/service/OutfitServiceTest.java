package outfitly.service;

import static org.junit.jupiter.api.Assertions.*;
import static outfitly.TestSupport.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outfitly.db.ClothingDao;
import outfitly.db.Database;
import outfitly.db.OutfitDao;
import outfitly.db.PlannerDao;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;

class OutfitServiceTest {
    private static final String OWNER = "owner@test.com";

    private Database db;
    private ClothingService wardrobe;
    private OutfitService outfits;
    private ClothingItem tee, jeans, shoes;

    @BeforeEach
    void setUp() {
        db = memoryDb();
        addUser(db, OWNER);
        wardrobe = new ClothingService(new ClothingDao(db), OWNER);
        outfits = new OutfitService(wardrobe, new OutfitDao(db), new PlannerDao(db), OWNER);
        tee = item("Tee", "Top");
        jeans = item("Jeans", "Bottom");
        shoes = item("Sneakers", "Shoes");
        wardrobe.add(tee);
        wardrobe.add(jeans);
        wardrobe.add(shoes);
    }

    @AfterEach
    void tearDown() { db.close(); }

    /** Wardrobe and outfits as they would be loaded after the app is restarted. */
    private OutfitService reload() {
        ClothingService w = new ClothingService(new ClothingDao(db), OWNER);
        return new OutfitService(w, new OutfitDao(db), new PlannerDao(db), OWNER);
    }

    // ---------- the model's own rules ----------

    @Test
    void anOutfitNeedsANameAndAtLeastOnePiece() {
        assertThrows(IllegalArgumentException.class, () -> new Outfit(" ", "Casual", List.of(tee)));
        assertThrows(IllegalArgumentException.class, () -> new Outfit("Look", "Casual", List.of()));
    }

    // ---------- saving and loading ----------

    @Test
    @DisplayName("a saved outfit comes back with its name, occasion and pieces in the same order")
    void outfitIsSavedWithItsPieces() {
        outfits.add(new Outfit("Office", "Work", List.of(tee, jeans, shoes)));
        Outfit back = reload().getAll().get(0);
        assertEquals("Office", back.getName());
        assertEquals("Work", back.getOccasion());
        assertEquals(3, back.getItems().size());
        assertEquals("Tee", back.getItems().get(0).getName());
        assertEquals("Jeans", back.getItems().get(1).getName());
        assertEquals("Sneakers", back.getItems().get(2).getName());
    }

    @Test
    void newestOutfitComesFirst() {
        outfits.add(new Outfit("Old", "Casual", List.of(tee)));
        outfits.add(new Outfit("New", "Casual", List.of(jeans)));
        List<Outfit> back = reload().getAll();
        assertEquals("New", back.get(0).getName());
        assertEquals("Old", back.get(1).getName());
    }

    @Test
    void favouriteIsSaved() {
        Outfit o = new Outfit("Look", "Casual", List.of(tee));
        outfits.add(o);
        outfits.toggleFavorite(o);
        assertTrue(reload().getAll().get(0).isFavorite());
        outfits.toggleFavorite(o);
        assertFalse(reload().getAll().get(0).isFavorite());
    }

    @Test
    @DisplayName("'I wore this' raises the outfit's counter and each piece's counter, and both are saved")
    void wornCountsAreSaved() {
        Outfit o = new Outfit("Look", "Casual", List.of(tee, jeans));
        outfits.add(o);
        outfits.markWorn(o);
        outfits.markWorn(o);

        OutfitService back = reload();
        assertEquals(2, back.getAll().get(0).getWornCount());
        assertEquals(2, back.getAll().get(0).getItems().get(0).getWornCount());
        assertEquals(4, new ClothingService(new ClothingDao(db), OWNER).totalWorn(), "2 pieces x 2 wears = 4 in total");
        assertEquals(0, shoes.getWornCount(), "pieces that were not in the outfit are unchanged");
    }

    @Test
    void deletingAnOutfitRemovesItsRows() throws Exception {
        Outfit o = new Outfit("Look", "Casual", List.of(tee, jeans));
        outfits.add(o);
        outfits.remove(o);
        assertEquals(0, reload().count());
        assertEquals(0, count(db, "SELECT COUNT(*) FROM outfits"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM outfit_items"));
    }

    // ---------- planner ----------

    @Test
    void aPlannedDayIsSavedAndReloaded() {
        Outfit o = new Outfit("Look", "Casual", List.of(tee));
        outfits.add(o);
        LocalDate day = LocalDate.of(2026, 12, 24);
        outfits.setPlan(day, o);
        OutfitService back = reload();
        assertTrue(back.hasPlan(day));
        assertEquals(o.getId(), back.getPlanned(day).getId());
        assertFalse(back.hasPlan(day.plusDays(1)));
    }

    @Test
    void planningTheSameDayAgainReplacesTheOutfit() throws Exception {
        Outfit a = new Outfit("A", "Casual", List.of(tee));
        Outfit b = new Outfit("B", "Casual", List.of(jeans));
        outfits.add(a);
        outfits.add(b);
        LocalDate day = LocalDate.of(2026, 12, 24);
        outfits.setPlan(day, a);
        outfits.setPlan(day, b);
        assertEquals("B", reload().getPlanned(day).getName());
        assertEquals(1, count(db, "SELECT COUNT(*) FROM planner"));
    }

    @Test
    void removingAPlanIsSaved() {
        Outfit o = new Outfit("Look", "Casual", List.of(tee));
        outfits.add(o);
        LocalDate day = LocalDate.of(2026, 12, 24);
        outfits.setPlan(day, o);
        outfits.removePlan(day);
        assertFalse(reload().hasPlan(day));
    }

    @Test
    void deletingAnOutfitAlsoClearsItsPlannerDays() throws Exception {
        Outfit o = new Outfit("Look", "Casual", List.of(tee));
        outfits.add(o);
        outfits.setPlan(LocalDate.of(2026, 12, 24), o);
        outfits.setPlan(LocalDate.of(2026, 12, 25), o);
        outfits.remove(o);
        assertFalse(outfits.hasPlan(LocalDate.of(2026, 12, 24)));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM planner"));
    }

    // ---------- deleting clothes that outfits use ----------

    @Test
    @DisplayName("deleting a clothing item removes it from the outfits that use it")
    void deletingAPieceShrinksTheOutfit() throws Exception {
        outfits.add(new Outfit("Look", "Casual", List.of(tee, jeans)));
        wardrobe.delete(tee);
        assertEquals(1, outfits.getAll().get(0).getItems().size());
        Outfit back = reload().getAll().get(0);
        assertEquals(1, back.getItems().size());
        assertEquals("Jeans", back.getItems().get(0).getName());
        assertEquals(1, count(db, "SELECT COUNT(*) FROM outfit_items"));
    }

    @Test
    @DisplayName("an outfit that loses its last piece is removed, together with its planner days")
    void outfitWithNoPiecesLeftDisappears() throws Exception {
        Outfit solo = new Outfit("Solo", "Casual", List.of(tee));
        outfits.add(solo);
        outfits.setPlan(LocalDate.of(2026, 12, 24), solo);

        wardrobe.delete(tee);

        assertEquals(0, outfits.count());
        assertFalse(outfits.hasPlan(LocalDate.of(2026, 12, 24)));
        assertEquals(0, reload().count());
        assertEquals(0, count(db, "SELECT COUNT(*) FROM outfits"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM planner"));
    }

    @Test
    void otherOutfitsAreNotAffectedWhenAPieceIsDeleted() {
        outfits.add(new Outfit("Uses tee", "Casual", List.of(tee, jeans)));
        outfits.add(new Outfit("No tee", "Casual", List.of(jeans, shoes)));
        wardrobe.delete(tee);
        OutfitService back = reload();
        assertEquals(2, back.count());
        assertEquals(2, back.getAll().get(0).getItems().size()); // "No tee"
        assertEquals(1, back.getAll().get(1).getItems().size()); // "Uses tee" lost one piece
    }

    // ---------- accounts ----------

    @Test
    void eachAccountSeesOnlyItsOwnOutfitsAndPlans() {
        addUser(db, "other@test.com");
        Outfit mine = new Outfit("Mine", "Casual", List.of(tee));
        outfits.add(mine);
        outfits.setPlan(LocalDate.of(2026, 12, 24), mine);

        ClothingService otherWardrobe = new ClothingService(new ClothingDao(db), "other@test.com");
        OutfitService other = new OutfitService(otherWardrobe, new OutfitDao(db), new PlannerDao(db), "other@test.com");
        assertEquals(0, other.count());
        assertFalse(other.hasPlan(LocalDate.of(2026, 12, 24)));
    }

    @Test
    void listenersAreToldAboutChanges() {
        int[] calls = {0};
        outfits.addListener(() -> calls[0]++);
        Outfit o = new Outfit("Look", "Casual", List.of(tee));
        outfits.add(o);
        outfits.toggleFavorite(o);
        outfits.setPlan(LocalDate.of(2026, 12, 24), o);
        outfits.remove(o);
        assertEquals(4, calls[0]);
    }
}

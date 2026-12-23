package outfitly.service;

import static org.junit.jupiter.api.Assertions.*;
import static outfitly.TestSupport.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outfitly.db.ClothingDao;
import outfitly.db.Database;
import outfitly.model.ClothingItem;

class ClothingServiceTest {
    private static final String OWNER = "owner@test.com";

    private Database db;
    private ClothingDao dao;
    private ClothingService wardrobe;

    @BeforeEach
    void setUp() {
        db = memoryDb();
        addUser(db, OWNER);
        dao = new ClothingDao(db);
        wardrobe = new ClothingService(dao, OWNER);
    }

    @AfterEach
    void tearDown() { db.close(); }

    /** The same wardrobe as it would be loaded after the app is restarted. */
    private ClothingService reload() { return new ClothingService(dao, OWNER); }

    @Test
    void aNewWardrobeIsEmpty() {
        assertEquals(0, wardrobe.count());
        assertTrue(wardrobe.getAll().isEmpty());
    }

    @Test
    @DisplayName("an added item is saved in the database and comes back with all its details")
    void addedItemIsSaved() {
        wardrobe.add(new ClothingItem("Navy Blazer", "Outerwear", "Navy", "Winter", "Work", null, "Slim fit"));
        ClothingItem back = reload().getAll().get(0);
        assertEquals("Navy Blazer", back.getName());
        assertEquals("Outerwear", back.getCategory());
        assertEquals("Navy", back.getColor());
        assertEquals("Winter", back.getSeason());
        assertEquals("Work", back.getOccasion());
        assertEquals("Slim fit", back.getNotes());
        assertNull(back.getImagePath());
        assertFalse(back.isFavorite());
        assertEquals(0, back.getWornCount());
    }

    @Test
    void itemsComeBackNewestFirst() {
        wardrobe.add(item("First", "Top"));
        wardrobe.add(item("Second", "Bottom"));
        wardrobe.add(item("Third", "Shoes"));
        List<ClothingItem> back = reload().getAll();
        assertEquals("Third", back.get(0).getName());
        assertEquals("Second", back.get(1).getName());
        assertEquals("First", back.get(2).getName());
    }

    @Test
    void anItemKeepsItsIdAndCreationTimeWhenReloaded() {
        ClothingItem original = item("Tee", "Top");
        wardrobe.add(original);
        ClothingItem back = reload().getAll().get(0);
        assertEquals(original.getId(), back.getId());
        assertEquals(original.getCreatedAt(), back.getCreatedAt());
    }

    @Test
    void aBlankNameIsRejectedAndNothingIsSaved() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> wardrobe.add(item("  ", "Top")));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM clothing_items"));
        assertEquals(0, wardrobe.count());
    }

    @Test
    void updateChangesEverythingAndIsSaved() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        wardrobe.update(tee, "  Linen Shirt ", "Top", "White", "Summer", "Formal", null, "Ironed");
        ClothingItem back = reload().getAll().get(0);
        assertEquals("Linen Shirt", back.getName());
        assertEquals("White", back.getColor());
        assertEquals("Summer", back.getSeason());
        assertEquals("Formal", back.getOccasion());
        assertEquals("Ironed", back.getNotes());
        assertEquals(1, reload().count(), "editing never creates a copy");
    }

    @Test
    void updateWithABlankNameIsRejected() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        assertThrows(IllegalArgumentException.class, () -> wardrobe.update(tee, " ", "Top", "Red", "Winter", "Casual", null, ""));
        assertEquals("Tee", reload().getAll().get(0).getName());
    }

    @Test
    void favouriteIsSavedAndCanBeSwitchedOff() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        wardrobe.toggleFavorite(tee);
        assertTrue(reload().getAll().get(0).isFavorite());
        assertEquals(1, reload().favoriteCount());
        wardrobe.toggleFavorite(tee);
        assertFalse(reload().getAll().get(0).isFavorite());
    }

    @Test
    void wornCounterIsSaved() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        tee.incrementWornCount();
        tee.incrementWornCount();
        wardrobe.save(tee);
        assertEquals(2, reload().getAll().get(0).getWornCount());
        assertEquals(2, reload().totalWorn());
    }

    @Test
    void deleteRemovesTheItemForGood() throws Exception {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        wardrobe.add(item("Jeans", "Bottom"));
        wardrobe.delete(tee);
        assertFalse(wardrobe.contains(tee));
        assertEquals(1, reload().count());
        assertEquals("Jeans", reload().getAll().get(0).getName());
        assertEquals(1, count(db, "SELECT COUNT(*) FROM clothing_items"));
    }

    @Test
    void deletingAnItemTellsTheDeleteListeners() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        ClothingItem[] heard = {null};
        wardrobe.addDeleteListener(i -> heard[0] = i);
        wardrobe.delete(tee);
        assertSame(tee, heard[0]);
    }

    @Test
    void filterWorksByCategoryAndFavourites() {
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        wardrobe.add(item("Jeans", "Bottom"));
        wardrobe.toggleFavorite(tee);
        ClothingService back = reload();
        assertEquals(2, back.filter("All").size());
        assertEquals(1, back.filter("Top").size());
        assertEquals(1, back.filter("Favorites").size());
        assertEquals(0, back.filter("Shoes").size());
    }

    @Test
    void eachAccountSeesOnlyItsOwnClothes() {
        addUser(db, "other@test.com");
        wardrobe.add(item("Mine", "Top"));
        ClothingService others = new ClothingService(dao, "other@test.com");
        assertEquals(0, others.count());
        others.add(item("Theirs", "Top"));
        assertEquals(1, reload().count());
        assertEquals("Mine", reload().getAll().get(0).getName());
    }

    @Test
    void listenersAreToldAboutChanges() {
        int[] calls = {0};
        wardrobe.addListener(() -> calls[0]++);
        ClothingItem tee = item("Tee", "Top");
        wardrobe.add(tee);
        wardrobe.toggleFavorite(tee);
        wardrobe.delete(tee);
        assertEquals(3, calls[0]);
    }

    // ---------- photos ----------

    private File pictureFile(int width, int height) throws Exception {
        File f = File.createTempFile("outfitly-photo", ".png");
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", f);
        return f;
    }

    @Test
    @DisplayName("a photo is copied into the wardrobe folder, shrunk to at most 1080 px, and removed again with the item")
    void photoIsStoredResizedAndDeletedWithTheItem() throws Exception {
        File original = pictureFile(2400, 1200);
        try {
            String path = wardrobe.saveImageLocally(original);
            File saved = new File(path);
            assertTrue(saved.isFile(), "the photo copy exists");
            assertTrue(ImageStore.isManaged(path), "it lives in the wardrobe folder");
            assertTrue(ImageIO.read(saved).getWidth() <= ImageStore.MAX_WIDTH, "it was shrunk");

            ClothingItem tee = new ClothingItem("Tee", "Top", "Red", "Summer", "Casual", path, "");
            wardrobe.add(tee);
            assertEquals(path, reload().getAll().get(0).getImagePath(), "only the path is stored in the database");

            wardrobe.delete(tee);
            assertFalse(saved.exists(), "the photo file is deleted with the item");
            assertTrue(original.exists(), "the user's own original is never touched");
        } finally {
            original.delete();
        }
    }

    @Test
    void replacingAPhotoDeletesTheOldOne() throws Exception {
        File a = pictureFile(300, 300), b = pictureFile(300, 300);
        try {
            String first = wardrobe.saveImageLocally(a);
            ClothingItem tee = new ClothingItem("Tee", "Top", "Red", "Summer", "Casual", first, "");
            wardrobe.add(tee);
            String second = wardrobe.saveImageLocally(b);
            wardrobe.update(tee, "Tee", "Top", "Red", "Summer", "Casual", second, "");
            assertFalse(new File(first).exists(), "old photo removed");
            assertTrue(new File(second).exists(), "new photo kept");
            assertEquals(second, reload().getAll().get(0).getImagePath());
            wardrobe.delete(tee);
        } finally {
            a.delete();
            b.delete();
        }
    }

    @Test
    void aFileThatIsNotAPictureIsRejected() throws Exception {
        File text = File.createTempFile("outfitly-notes", ".txt");
        try {
            assertThrows(java.io.IOException.class, () -> wardrobe.saveImageLocally(text));
        } finally {
            text.delete();
        }
    }
}

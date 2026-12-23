package outfitly.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import outfitly.db.ClothingDao;
import outfitly.model.ClothingItem;

/**
 * Wardrobe operations: read (newest first), add, update, toggle favourite, delete and photo saving.
 * Same operations as the Flutter app's ClothingService. Every change is saved to the SQLite database
 * (through ClothingDao) and the wardrobe is loaded back from it when the app starts.
 */
public class ClothingService {

    private final ClothingDao dao;
    private final String owner; // email of the account this wardrobe belongs to
    private final List<ClothingItem> items = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private final List<Consumer<ClothingItem>> deleteListeners = new ArrayList<>();

    /** Loads the owner's wardrobe from the database. */
    public ClothingService(ClothingDao dao, String owner) {
        this.dao = dao;
        this.owner = owner;
        this.items.addAll(dao.findAll(owner)); // already newest first
    }

    /** Screens register here so they redraw whenever the wardrobe changes. */
    public void addListener(Runnable listener) { listeners.add(listener); }
    public void removeListener(Runnable listener) { listeners.remove(listener); }

    /** Called with the item that was just deleted (the outfits use it to drop that piece). */
    public void addDeleteListener(Consumer<ClothingItem> listener) { deleteListeners.add(listener); }

    private void fireChanged() { for (Runnable r : new ArrayList<>(listeners)) r.run(); }

    // ---------- create ----------
    public void add(ClothingItem item) {
        requireName(item.getName());
        dao.insert(owner, item);
        items.add(0, item); // newest first
        fireChanged();
    }

    // ---------- update ----------
    /** Changes every editable field of an existing item. A replaced photo file is deleted from disk. */
    public void update(ClothingItem item, String name, String category, String color, String season,
                       String occasion, String imagePath, String notes) {
        if (!items.contains(item)) throw new IllegalArgumentException("That item no longer exists.");
        requireName(name);
        String oldPath = item.getImagePath();
        item.setName(name.trim());
        item.setCategory(category);
        item.setColor(color);
        item.setSeason(season);
        item.setOccasion(occasion);
        item.setImagePath(imagePath);
        item.setNotes(notes == null ? "" : notes.trim());
        dao.update(item);
        if (oldPath != null && !oldPath.equals(imagePath)) ImageStore.deleteIfManaged(oldPath);
        fireChanged();
    }

    public void toggleFavorite(ClothingItem item) {
        item.setFavorite(!item.isFavorite());
        dao.update(item);
        fireChanged();
    }

    /** Saves an item's current values (used by OutfitService after the worn counters change). */
    void save(ClothingItem item) { dao.update(item); }

    // ---------- delete ----------
    /** Removes the item, deletes its photo file from the wardrobe folder and tells the delete listeners. */
    public void delete(ClothingItem item) {
        if (!items.contains(item)) return;
        dao.delete(item.getId());
        items.remove(item);
        ImageStore.deleteIfManaged(item.getImagePath());
        for (Consumer<ClothingItem> l : new ArrayList<>(deleteListeners)) l.accept(item);
        fireChanged();
    }

    /** Copies a picked photo into the app's wardrobe folder (resized) and returns the path to store. */
    public String saveImageLocally(File picked) throws IOException { return ImageStore.save(picked); }

    // ---------- read ----------
    public List<ClothingItem> getAll() { return Collections.unmodifiableList(new ArrayList<>(items)); }
    public boolean contains(ClothingItem item) { return items.contains(item); }

    public ClothingItem findById(String id) {
        for (ClothingItem i : items) if (i.getId().equals(id)) return i;
        return null;
    }

    /** filter is "All", "Favorites" or a category name. */
    public List<ClothingItem> filter(String filter) {
        List<ClothingItem> result = new ArrayList<>();
        for (ClothingItem i : items) {
            if (filter.equals("All")
                    || (filter.equals("Favorites") && i.isFavorite())
                    || i.getCategory().equals(filter)) {
                result.add(i);
            }
        }
        return result;
    }

    public List<ClothingItem> recent(int n) { return new ArrayList<>(items.subList(0, Math.min(n, items.size()))); }
    public int count() { return items.size(); }

    public int favoriteCount() {
        int c = 0;
        for (ClothingItem i : items) if (i.isFavorite()) c++;
        return c;
    }

    public int totalWorn() {
        int c = 0;
        for (ClothingItem i : items) c += i.getWornCount();
        return c;
    }

    private static void requireName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Enter a name");
    }
}

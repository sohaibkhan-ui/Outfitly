package outfitly.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** A saved combination of wardrobe items. */
public class Outfit {
    private final String id;
    private final String name;
    private final String occasion;
    private final List<ClothingItem> items;
    private boolean favorite;
    private int wornCount;
    private final LocalDateTime createdAt;

    public Outfit(String name, String occasion, List<ClothingItem> items) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Enter an outfit name.");
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Choose at least one clothing item.");
        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.occasion = occasion == null ? "Casual" : occasion;
        this.items = new ArrayList<>(items);
        this.createdAt = LocalDateTime.now();
    }

    /** Rebuilds an outfit that was stored in the database. */
    public Outfit(String id, String name, String occasion, List<ClothingItem> items,
                  boolean favorite, int wornCount, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.occasion = occasion;
        this.items = new ArrayList<>(items);
        this.favorite = favorite;
        this.wornCount = wornCount;
        this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getOccasion() { return occasion; }
    public List<ClothingItem> getItems() { return Collections.unmodifiableList(items); }
    /** Removes a piece (used when it is deleted from the wardrobe). Returns true if it was part of the outfit. */
    public boolean removeItem(ClothingItem item) { return items.remove(item); }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean value) { favorite = value; }
    public int getWornCount() { return wornCount; }
    public void markWorn() { wornCount++; for (ClothingItem item : items) item.incrementWornCount(); }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

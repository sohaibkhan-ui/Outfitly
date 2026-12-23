package outfitly.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** One piece of clothing in the user's wardrobe. */
public class ClothingItem {

    public static final String[] CATEGORIES = {"Top", "Bottom", "Shoes", "Outerwear", "Accessory"};
    public static final String[] COLORS = {"Black", "White", "Grey", "Beige", "Brown", "Red", "Pink",
            "Orange", "Yellow", "Green", "Blue", "Navy", "Purple"};
    public static final String[] SEASONS = {"All-season", "Summer", "Winter", "Spring/Autumn"};
    public static final String[] OCCASIONS = {"Casual", "Work", "Formal", "Party", "Sport"};

    private final String id;
    private String name;
    private String category;
    private String color;
    private String season;
    private String occasion;
    private String imagePath;
    private String notes;
    private int wornCount;
    private boolean favorite;
    private final LocalDateTime createdAt;

    public ClothingItem(String name, String category, String color, String season,
                        String occasion, String imagePath, String notes) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.category = category;
        this.color = color;
        this.season = season;
        this.occasion = occasion;
        this.imagePath = imagePath;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
    }

    /** Rebuilds an item that was stored in the database (keeps its id, counters and creation time). */
    public ClothingItem(String id, String name, String category, String color, String season, String occasion,
                        String imagePath, String notes, int wornCount, boolean favorite, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.color = color;
        this.season = season;
        this.occasion = occasion;
        this.imagePath = imagePath;
        this.notes = notes;
        this.wornCount = wornCount;
        this.favorite = favorite;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getColor() { return color; }
    public String getSeason() { return season; }
    public String getOccasion() { return occasion; }
    public String getImagePath() { return imagePath; }
    public String getNotes() { return notes; }
    public int getWornCount() { return wornCount; }
    public boolean isFavorite() { return favorite; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setColor(String color) { this.color = color; }
    public void setSeason(String season) { this.season = season; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public void incrementWornCount() { this.wornCount++; }
}

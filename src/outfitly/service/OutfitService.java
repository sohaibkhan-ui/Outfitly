package outfitly.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import outfitly.db.OutfitDao;
import outfitly.db.PlannerDao;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;

/**
 * The account's outfits and its day-to-outfit planner. Everything is saved to the SQLite database
 * (OutfitDao, PlannerDao) and loaded back at start-up.
 */
public class OutfitService {
    private final OutfitDao outfitDao;
    private final PlannerDao plannerDao;
    private final ClothingService clothing;
    private final String owner;

    private final List<Outfit> outfits = new ArrayList<>();
    private final Map<LocalDate, String> plans = new HashMap<>();
    private final List<Runnable> listeners = new ArrayList<>();

    /**
     * Loads the owner's outfits and plans, and links the outfits to the wardrobe: when a clothing item is
     * deleted it also disappears from every outfit.
     */
    public OutfitService(ClothingService clothing, OutfitDao outfitDao, PlannerDao plannerDao, String owner) {
        this.clothing = clothing;
        this.outfitDao = outfitDao;
        this.plannerDao = plannerDao;
        this.owner = owner;
        outfits.addAll(outfitDao.findAll(owner, clothing::findById)); // newest first
        for (Map.Entry<LocalDate, String> e : plannerDao.findAll(owner).entrySet()) {
            if (findById(e.getValue()) != null) plans.put(e.getKey(), e.getValue());
        }
        clothing.addDeleteListener(this::forgetItem);
    }

    /** Drops a deleted piece from all outfits. An outfit left with no pieces is removed, with its planner days. */
    public void forgetItem(ClothingItem item) {
        boolean any = false;
        for (Iterator<Outfit> it = outfits.iterator(); it.hasNext();) {
            Outfit o = it.next();
            if (!o.removeItem(item)) continue; // the database rows for the piece were removed by ON DELETE CASCADE
            any = true;
            if (o.getItems().isEmpty()) {
                it.remove();
                outfitDao.delete(o.getId()); // cascades to its planner days
                plans.values().removeIf(id -> id.equals(o.getId()));
            }
        }
        if (any) changed();
    }

    public void addListener(Runnable r) { listeners.add(r); }
    public void removeListener(Runnable r) { listeners.remove(r); }
    private void changed() { for (Runnable r : new ArrayList<>(listeners)) r.run(); }

    public void add(Outfit outfit) {
        outfitDao.insert(owner, outfit);
        outfits.add(0, outfit);
        changed();
    }

    public List<Outfit> getAll() { return Collections.unmodifiableList(new ArrayList<>(outfits)); }

    public Outfit findById(String id) {
        for (Outfit o : outfits) if (o.getId().equals(id)) return o;
        return null;
    }

    public void toggleFavorite(Outfit outfit) {
        outfit.setFavorite(!outfit.isFavorite());
        outfitDao.update(outfit);
        changed();
    }

    /** Records that the outfit was worn today (also raises each piece's worn count) and refreshes all screens. */
    public void markWorn(Outfit outfit) {
        outfit.markWorn();
        outfitDao.update(outfit);
        for (ClothingItem item : outfit.getItems()) clothing.save(item);
        changed();
    }

    public void remove(Outfit outfit) {
        outfitDao.delete(outfit.getId()); // cascades to the planner
        outfits.remove(outfit);
        plans.values().removeIf(id -> id.equals(outfit.getId()));
        changed();
    }

    public void setPlan(LocalDate day, Outfit outfit) {
        plannerDao.put(owner, day, outfit.getId());
        plans.put(day, outfit.getId());
        changed();
    }

    public void removePlan(LocalDate day) {
        plannerDao.remove(owner, day);
        plans.remove(day);
        changed();
    }

    public Outfit getPlanned(LocalDate day) {
        String id = plans.get(day);
        return id == null ? null : findById(id);
    }

    public boolean hasPlan(LocalDate day) { return plans.containsKey(day); }
    public int count() { return outfits.size(); }
}

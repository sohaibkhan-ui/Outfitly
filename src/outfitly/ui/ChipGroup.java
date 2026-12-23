package outfitly.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** A row of choice chips where exactly one can be selected (Category, Season, Occasion). Starts with none selected. */
final class ChipGroup extends JPanel {
    private final String[] options;
    private final List<RoundButton> chips = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private String selected;

    ChipGroup(String[] options, int widthHint) {
        super(new WrapLayout(FlowLayout.LEFT, 0, 0, widthHint));
        this.options = options;
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String option : options) {
            RoundButton chip = RoundButton.chip(option);
            chip.addActionListener(e -> setSelected(option));
            chips.add(chip);
            JPanel cell = new JPanel(new BorderLayout()); // the cell's border is the gap between chips
            cell.setOpaque(false);
            cell.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));
            cell.add(chip, BorderLayout.CENTER);
            add(cell);
        }
    }

    /** The chosen option, or null while nothing is chosen. */
    String getSelected() { return selected; }

    void setSelected(String option) {
        selected = option;
        for (int i = 0; i < options.length; i++) chips.get(i).setActive(options[i].equals(option));
        for (Runnable r : listeners) r.run();
    }

    void addChangeListener(Runnable r) { listeners.add(r); }
}

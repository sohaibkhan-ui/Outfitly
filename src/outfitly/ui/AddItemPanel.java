package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import outfitly.model.ClothingItem;
import outfitly.service.ClothingService;

/**
 * The add / edit clothing form. With no item it adds a new one; given an item it edits it ("Edit item" /
 * "Save changes"). Category, season and occasion are chips, the colour is a swatch, and nothing is
 * pre-selected when adding.
 */
public class AddItemPanel extends JPanel {

    private final ClothingService service;
    private final ClothingItem editing;     // null = add mode
    private final Runnable onDone;
    private final RoundButton saveButton;
    private File newPhoto;                  // photo chosen in this session (not saved yet)

    final JTextField name = Theme.field("Item name");
    final JTextArea notes = new JTextArea(3, 20);
    final ChipGroup category = new ChipGroup(ClothingItem.CATEGORIES, 330);
    final ColorSwatches color = new ColorSwatches(330);
    final ChipGroup season = new ChipGroup(ClothingItem.SEASONS, 300);
    final ChipGroup occasion = new ChipGroup(ClothingItem.OCCASIONS, 300);
    private final PhotoBox photoBox = new PhotoBox();
    final JLabel error = Theme.label(" ", Theme.SMALL, Theme.ERROR);

    public AddItemPanel(ClothingService service, Runnable onDone) { this(service, null, onDone); }

    /** onDone runs after saving or cancelling (the dialog closes itself). */
    public AddItemPanel(ClothingService service, ClothingItem editing, Runnable onDone) {
        super(new BorderLayout(26, 0));
        this.service = service;
        this.editing = editing;
        this.onDone = onDone;
        this.saveButton = RoundButton.filled(editing == null ? "Save item" : "Save changes").compact();
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 24, 30));
        add(buildPhotoColumn(), BorderLayout.WEST);
        add(buildForm(), BorderLayout.CENTER);
        if (editing != null) prefill(editing);
    }

    @Override public void addNotify() {
        super.addNotify();
        JRootPane root = getRootPane();
        if (root != null) root.setDefaultButton(saveButton);
    }

    private void prefill(ClothingItem i) {
        name.setText(i.getName());
        notes.setText(i.getNotes() == null ? "" : i.getNotes());
        category.setSelected(i.getCategory());
        color.setSelected(i.getColor());
        season.setSelected(i.getSeason());
        occasion.setSelected(i.getOccasion());
        BufferedImage existing = Images.forItem(i);
        if (existing != null) photoBox.setImage(existing);
    }

    // ---------- layout ----------

    private JComponent buildPhotoColumn() {
        photoBox.setPreferredSize(new Dimension(210, 290));
        photoBox.setMaximumSize(new Dimension(210, 290));
        photoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundButton choose = RoundButton.outlined("Choose photo").compact();
        choose.setAlignmentX(Component.LEFT_ALIGNMENT);
        choose.addActionListener(e -> choosePhoto());
        JLabel caption = Theme.label("Optional \u00B7 JPG or PNG", Theme.SMALL, Theme.MUTED);
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(Box.createVerticalStrut(52));
        col.add(photoBox);
        col.add(Box.createVerticalStrut(12));
        col.add(choose);
        col.add(Box.createVerticalStrut(6));
        col.add(caption);
        return col;
    }

    private JComponent buildForm() {
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eyebrow = Theme.eyebrow(editing == null ? "New piece" : "Editing", Theme.ACCENT);
        JLabel title = Theme.label(editing == null ? "Add clothing item" : "Edit item", Theme.display(24), Theme.TEXT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(eyebrow);
        head.add(Box.createVerticalStrut(4));
        head.add(title);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        // left column of the form
        JPanel a = column(330);
        a.add(Theme.labeled("Name", name));
        a.add(Box.createVerticalStrut(14));
        a.add(Theme.labeled("Category", category));
        a.add(Box.createVerticalStrut(6));
        a.add(Theme.labeled("Colour", color));

        // right column of the form
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setFont(Theme.BODY);
        notes.setForeground(Theme.TEXT);
        notes.setCaretColor(Theme.ACCENT);
        notes.setOpaque(false);
        notes.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        RoundPanel notesBox = new RoundPanel(14, Color.WHITE, Theme.BORDER);
        notesBox.setLayout(new BorderLayout());
        notesBox.add(notes, BorderLayout.CENTER);
        JPanel b = column(300);
        b.add(Theme.labeled("Season", season));
        b.add(Box.createVerticalStrut(6));
        b.add(Theme.labeled("Occasion", occasion));
        b.add(Box.createVerticalStrut(6));
        b.add(Theme.labeled("Notes (optional)", notesBox));

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.NONE;
        c.weighty = 1;
        c.gridy = 0;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 26);
        columns.add(a, c);
        c.gridx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        columns.add(b, c);
        c.gridx = 2;
        c.weightx = 1;
        columns.add(Box.createGlue(), c);

        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        cancel.addActionListener(e -> onDone.run());
        saveButton.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(saveButton);
        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        foot.add(error, BorderLayout.CENTER);
        foot.add(buttons, BorderLayout.EAST);

        JPanel form = new JPanel(new BorderLayout());
        form.setOpaque(false);
        form.add(head, BorderLayout.NORTH);
        form.add(columns, BorderLayout.CENTER);
        form.add(foot, BorderLayout.SOUTH);
        return form;
    }

    /** A form column with a fixed width whose height follows its content. */
    private static JPanel column(int width) {
        JPanel p = new JPanel() {
            @Override public Dimension getPreferredSize() {
                return new Dimension(width, super.getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    // ---------- photo ----------

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a photo");
        chooser.setFileFilter(new FileNameExtensionFilter("Images (jpg, jpeg, jfif, png, gif, bmp)",
                "jpg", "jpeg", "jfif", "png", "gif", "bmp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) applyPhoto(chooser.getSelectedFile());
    }

    /** Shows the picture in the preview box, or explains why it cannot be used. */
    void applyPhoto(File chosen) {
        BufferedImage img = Images.file(chosen, 700);
        if (img == null) {
            error.setText("Could not open that file. Please choose a JPG or PNG picture.");
            return;
        }
        newPhoto = chosen;
        photoBox.setImage(img);
        error.setText(" ");
    }

    // ---------- save ----------

    void save() {
        String n = name.getText().trim();
        if (n.isEmpty()) { error.setText("Enter a name"); return; }
        String cat = category.getSelected(), col = color.getSelected(),
                sea = season.getSelected(), occ = occasion.getSelected();
        if (cat == null) { error.setText("Please choose a category."); return; }
        if (col == null) { error.setText("Please choose a colour."); return; }
        if (sea == null) { error.setText("Please choose a season."); return; }
        if (occ == null) { error.setText("Please choose an occasion."); return; }
        String noteText = notes.getText().trim();
        try {
            String path = editing == null ? null : editing.getImagePath();
            if (newPhoto != null) path = service.saveImageLocally(newPhoto);
            if (editing == null) service.add(new ClothingItem(n, cat, col, sea, occ, path, noteText));
            else service.update(editing, n, cat, col, sea, occ, path, noteText);
            onDone.run();
        } catch (IllegalArgumentException ex) {
            error.setText(ex.getMessage());
        } catch (IOException ex) {
            error.setText("Could not save the photo. Please try again.");
        }
    }

    /** Dashed photo box that shows the chosen photo whole (not cropped) and opens the file chooser when clicked. */
    private final class PhotoBox extends JComponent {
        private BufferedImage image;

        PhotoBox() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { choosePhoto(); }
            });
        }

        void setImage(BufferedImage img) { this.image = img; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int w = getWidth(), h = getHeight();
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
            if (image != null) {
                double s = Math.min((w - 20.0) / image.getWidth(), (h - 20.0) / image.getHeight());
                int dw = (int) (image.getWidth() * s), dh = (int) (image.getHeight() * s);
                g.setClip(new RoundRectangle2D.Float(10, 10, w - 20, h - 20, 14, 14));
                g.drawImage(Images.scale(image, dw, dh), (w - dw) / 2, (h - dh) / 2, null);
                g.setClip(null);
                g.setColor(Theme.BORDER);
                g.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            } else {
                g.setColor(new Color(0xD8D1C5));
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 5f}, 0f));
                g.drawRoundRect(1, 1, w - 3, h - 3, 20, 20);
                g.setColor(Theme.ACCENT);
                g.setFont(Theme.ui(Font.PLAIN, 34));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("+", (w - fm.stringWidth("+")) / 2, h / 2 - 2);
                g.setColor(Theme.MUTED);
                g.setFont(Theme.BODY);
                fm = g.getFontMetrics();
                String t = "Add a photo";
                g.drawString(t, (w - fm.stringWidth(t)) / 2, h / 2 + 24);
            }
            g.dispose();
        }
    }
}

package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;
import outfitly.service.OutfitService;

/** Planner: a month calendar on the left, and the outfit planned for the selected day on the right. */
public class PlannerPanel extends JPanel {
    private final OutfitService outfits;
    private LocalDate selected = LocalDate.now();
    private YearMonth month = YearMonth.now();

    private final JLabel monthTitle = Theme.label("", Theme.display(22), Theme.TEXT);
    private final JPanel dayGrid = new JPanel(new GridLayout(6, 7, 4, 4));
    private final JPanel details = new JPanel();

    public PlannerPanel(OutfitService outfits) {
        this.outfits = outfits;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(30, 36, 16, 36));
        head.add(PageHeader.create("Plan ahead", "Outfit Planner",
                Theme.label("Choose a date and plan what you will wear.", Theme.BODY, Theme.MUTED), null), BorderLayout.CENTER);
        add(head, BorderLayout.NORTH);

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 0;
        c.gridx = 0;
        c.weightx = 0.58;
        c.insets = new Insets(0, 0, 0, 10);
        row.add(buildCalendarCard(), c);
        c.gridx = 1;
        c.weightx = 0.42;
        c.insets = new Insets(0, 10, 0, 0);
        row.add(buildDetailsCard(), c);

        PagePanel page = new PagePanel();
        page.setLayout(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(6, 36, 32, 36));
        page.add(row, BorderLayout.NORTH);
        add(Theme.styleScroll(new JScrollPane(page)), BorderLayout.CENTER);

        outfits.addListener(() -> { refreshCalendar(); refreshDetails(); });
        refreshCalendar();
        refreshDetails();
    }

    // ---------- calendar ----------

    private JComponent buildCalendarCard() {
        RoundPanel card = new RoundPanel(22, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        RoundButton prev = RoundButton.outlined("\u2039").compact();
        RoundButton next = RoundButton.outlined("\u203A").compact();
        prev.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        next.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        prev.setToolTipText("Previous month");
        next.setToolTipText("Next month");
        prev.addActionListener(e -> { month = month.minusMonths(1); refreshCalendar(); });
        next.addActionListener(e -> { month = month.plusMonths(1); refreshCalendar(); });
        monthTitle.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(prev, BorderLayout.WEST);
        bar.add(monthTitle, BorderLayout.CENTER);
        bar.add(next, BorderLayout.EAST);

        JPanel weekdays = new JPanel(new GridLayout(1, 7, 4, 4));
        weekdays.setOpaque(false);
        for (String d : new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
            JLabel l = Theme.label(d, Theme.SMALL_BOLD, Theme.MUTED);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            weekdays.add(l);
        }
        dayGrid.setOpaque(false);
        JPanel gridArea = new JPanel(new BorderLayout(0, 6));
        gridArea.setOpaque(false);
        gridArea.add(weekdays, BorderLayout.NORTH);
        gridArea.add(dayGrid, BorderLayout.CENTER);

        card.add(bar, BorderLayout.NORTH);
        card.add(gridArea, BorderLayout.CENTER);
        return card;
    }

    private void refreshCalendar() {
        monthTitle.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear());
        dayGrid.removeAll();
        LocalDate first = month.atDay(1);
        int offset = first.getDayOfWeek().getValue() - 1;
        int rows = (offset + month.lengthOfMonth() + 6) / 7; // 4, 5 or 6 weeks
        dayGrid.setLayout(new GridLayout(rows, 7, 4, 4));
        LocalDate start = first.minusDays(offset);
        for (int i = 0; i < rows * 7; i++) dayGrid.add(new DayCell(start.plusDays(i)));
        dayGrid.revalidate();
        dayGrid.repaint();
    }

    /** One day in the calendar: a number, a ring for today, a filled circle when selected, a dot when planned. */
    private final class DayCell extends JComponent {
        private final LocalDate date;
        private boolean hover;

        DayCell(LocalDate date) {
            this.date = date;
            setPreferredSize(new Dimension(58, 54));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    selected = date;
                    month = YearMonth.from(date);
                    refreshCalendar();
                    refreshDetails();
                }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int d = Math.min(w, h) - 8;
            int x = (w - d) / 2, y = (h - d) / 2;
            boolean inMonth = YearMonth.from(date).equals(month);
            boolean sel = date.equals(selected);
            boolean today = date.equals(LocalDate.now());

            if (sel) {
                g.setColor(Theme.PRIMARY);
                g.fillOval(x, y, d, d);
            } else if (hover) {
                g.setColor(Theme.SUBTLE);
                g.fillOval(x, y, d, d);
            }
            if (today && !sel) {
                g.setColor(Theme.ACCENT);
                g.setStroke(new BasicStroke(1.8f));
                g.drawOval(x, y, d, d);
            }
            g.setFont(sel || today ? Theme.BOLD : Theme.BODY);
            g.setColor(sel ? Color.WHITE : inMonth ? Theme.TEXT : new Color(0xC9C3B9));
            String s = String.valueOf(date.getDayOfMonth());
            FontMetrics fm = g.getFontMetrics();
            g.drawString(s, (w - fm.stringWidth(s)) / 2, h / 2 + fm.getAscent() / 2 - 3);

            if (outfits.hasPlan(date)) {
                g.setColor(sel ? Color.WHITE : Theme.ACCENT);
                g.fillOval(w / 2 - 3, y + d - 12, 6, 6);
            }
            g.dispose();
        }
    }

    // ---------- selected day ----------

    private JComponent buildDetailsCard() {
        RoundPanel card = new RoundPanel(22, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        card.add(details, BorderLayout.NORTH);
        return card;
    }

    private void left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(c);
    }

    private void refreshDetails() {
        details.removeAll();
        boolean isToday = selected.equals(LocalDate.now());

        left(Theme.eyebrow(isToday ? "Today" : "Selected day", Theme.ACCENT));
        details.add(Box.createVerticalStrut(4));
        left(Theme.label(selected.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)),
                Theme.display(24), Theme.TEXT));
        details.add(Box.createVerticalStrut(2));
        left(Theme.label(String.valueOf(selected.getYear()), Theme.SMALL, Theme.MUTED));
        details.add(Box.createVerticalStrut(18));

        Outfit planned = outfits.getPlanned(selected);
        if (planned == null) {
            boolean stale = outfits.hasPlan(selected); // a plan exists but its outfit was deleted
            left(Theme.label(stale ? "The planned outfit no longer exists." : "Nothing planned for this day.",
                    Theme.BODY, Theme.MUTED));
            details.add(Box.createVerticalStrut(16));
            RoundButton plan = RoundButton.filled("+  Plan an outfit").compact();
            plan.addActionListener(e -> chooseOutfit());
            left(plan);
            if (stale) {
                details.add(Box.createVerticalStrut(8));
                RoundButton clear = RoundButton.outlined("Clear this day").compact();
                clear.addActionListener(e -> outfits.removePlan(selected));
                left(clear);
            }
        } else {
            left(Theme.label(planned.getName(), Theme.H2, Theme.TEXT));
            details.add(Box.createVerticalStrut(6));
            left(Theme.rowLeft(0, (JComponent) Theme.pill(planned.getOccasion(), Theme.ACCENT_TINT, Theme.ACCENT_DARK)));
            details.add(Box.createVerticalStrut(14));

            List<JComponent> pics = new java.util.ArrayList<>();
            for (ClothingItem item : planned.getItems()) pics.add(new ItemPicture(item, 78, 14));
            left(Theme.rowLeft(8, pics.toArray(new JComponent[0])));
            details.add(Box.createVerticalStrut(16));

            RoundButton change = RoundButton.outlined("Change").compact();
            change.addActionListener(e -> chooseOutfit());
            RoundButton remove = RoundButton.outlined("Remove").compact();
            remove.addActionListener(e -> outfits.removePlan(selected));
            if (isToday) {
                RoundButton worn = RoundButton.filled("I wore this today").compact();
                worn.addActionListener(e -> {
                    outfits.markWorn(planned);
                    Dialogs.info(this, "Logged", "Enjoy your outfit!");
                });
                left(Theme.rowLeft(8, change, remove, worn));
            } else {
                left(Theme.rowLeft(8, change, remove));
            }
        }
        details.revalidate();
        details.repaint();
    }

    private void chooseOutfit() {
        List<Outfit> all = outfits.getAll();
        if (all.isEmpty()) {
            Dialogs.info(this, "No outfits yet", "Create an outfit first in the Outfits tab.");
            return;
        }
        Outfit chosen = OutfitPickerDialog.pick(this, all,
                "For " + selected.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)));
        if (chosen != null) outfits.setPlan(selected, chosen);
    }
}

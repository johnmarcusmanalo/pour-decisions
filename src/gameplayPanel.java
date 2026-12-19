import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** The in-game screen: player sidebar on the left, walk / quests / drinks / shop on the right. */
public class gameplayPanel extends BackgroundPanel {
    private static final String[] SHOP_NAMES  = {"Tubig", "Kape", "Lambanog", "Sardinas", "Balut", "Candy"};
    private static final int[]    SHOP_PRICES = {5, 12, 8, 10, 15, 4};
    private static final String[] SHOP_INFO   = {"-10% drowsy", "-30% drowsy", "tipsy, +15% drowsy",
                                                 "for a friend", "-20% drowsy", "-5% drowsy"};

    private final Runnable onQuit, onPlayAgain;
    private GameState state = new GameState();
    private String view = "walk";
    private String note = "";      // feedback line at the bottom

    public gameplayPanel(Runnable onQuit, Runnable onPlayAgain) {
        super("newgame_bg");
        this.onQuit = onQuit;
        this.onPlayAgain = onPlayAgain;
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    void start(GameState s) {
        state = s;
        view = "walk";
        note = "";
        refresh();
    }

    /** Rebuilds the screen from the state, so what you see is always up to date. */
    private boolean over() {
        return state.isAsleep() || (state.isHome() && !state.mustAnswer());
    }

    /** Rebuilds the screen from the state, so what you see is always up to date. */
    private void refresh() {
        removeAll();
        getInputMap(WHEN_IN_FOCUSED_WINDOW).clear();
        getActionMap().clear();
        add(sidebar(), BorderLayout.WEST);

        JPanel main = Helper.clear(new BorderLayout(0, 12));
        main.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        main.add(topBar(), BorderLayout.NORTH);
        if (over()) main.add(ending());
        else if (view.equals("quests")) main.add(quests());
        else if (view.equals("drinks")) main.add(drinks());
        else if (view.equals("shop")) main.add(shop());
        else main.add(walkScreen());
        add(main, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void open(String newView) {
        view = newView;
        note = "";
        refresh();
    }

    /** Lets a keyboard key press a button. */
    private void shortcut(String key, AbstractButton button) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { button.doClick(); }
        });
    }

    private JComponent sidebar() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(gamePallete.MAROON);
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 2, gamePallete.GOLD),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)));
        side.setPreferredSize(new Dimension(260, 800));

        String mood = state.moodNow();
        Helper.stack(side, Helper.label("player", new Font("Serif", Font.BOLD, 26), gamePallete.GOLD), 34, 14);
        Helper.stack(side, new Portrait("player_" + mood.toLowerCase().replace(" ", ""), "player", mood), 210, 10);
        Helper.stack(side, Helper.label(mood, gamePallete.plain(18), gamePallete.WHITE), 26, 18);

        JPanel stats = Helper.clear(new GridLayout(1, 2, 10, 0));
        stats.add(stat("karma", state.karma));
        stats.add(stat("coins", state.coins));
        Helper.stack(side, stats, 76, 28);

        for (String name : new String[]{"quests", "drinks", "shop"}) {
            boolean active = view.equals(name) && !over();
            JButton b = active ? Helper.goldButton(name, 20) : Helper.maroonButton(name, 20);
            b.setEnabled(!over());
            b.addActionListener(e -> open(active ? "walk" : name));
            Helper.stack(side, b, 52, 12);
        }
        GridBagConstraints filler = new GridBagConstraints();   // keeps everything at the top
        filler.gridx = 0;
        filler.weighty = 1;
        side.add(Box.createGlue(), filler);
        return side;
    }

    private JComponent stat(String name, int value) {
        JPanel c = Helper.card(new GridLayout(2, 1), 8);
        c.add(Helper.label("" + value, gamePallete.bold(26), gamePallete.GOLD));
        c.add(Helper.label(name, gamePallete.plain(15), gamePallete.WHITE));
        return c;
    }

    private JComponent topBar() {
        JPanel bar = Helper.clear(new BorderLayout());
        JButton quit = Helper.maroonButton("quit", 17);
        quit.addActionListener(e -> quit());
        JButton save = Helper.maroonButton("save", 17);
        save.addActionListener(e -> {
            note = state.save() ? "Game saved. You can continue it from the main menu."
                    : "Save failed. Check the console.";
            view = "walk";
            refresh();
        });
        quit.setPreferredSize(new Dimension(96, 40));
        save.setPreferredSize(new Dimension(96, 40));
        bar.add(quit, BorderLayout.WEST);
        bar.add(Helper.label("brgy. di makita", new Font("Serif", Font.BOLD, 26), gamePallete.GOLD), BorderLayout.CENTER);
        bar.add(save, BorderLayout.EAST);
        return bar;
    }

    private void quit() {
        if (over()) {
            onQuit.run();
            return;
        }
        String[] options = {"Save and quit", "Quit without saving", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Save your walk before leaving?", "Quit",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            if (state.save()) onQuit.run();
            else {
                note = "Save failed. Check the console.";
                refresh();
            }
        } else if (choice == 1) {
            onQuit.run();
        }
    }

    /** Top to bottom: who you met, your status, your advice, then walk. */
    private JComponent walkScreen() {
        Encounter who = state.current();
        JPanel column = Helper.clear(new GridBagLayout());

        JPanel speechCard = Helper.card(new BorderLayout(20, 0), 20);
        String title = "The road is quiet";
        String speech = "Tahimik ang daan. Malalakas na kuliglig lang ang maririnig mo.";
        if (who != null) {
            title = state.answered >= 0 ? who.name + " replied" : who.name;
            speech = state.answered >= 0 ? who.choices[state.answered].reply : who.line;
            Portrait face = new Portrait(who.id, who.id.equals("muning") ? "cat" : who.id, "");
            face.setPreferredSize(new Dimension(170, 170));
            speechCard.add(face, BorderLayout.WEST);
        }
        JPanel words = Helper.clear(new BorderLayout(0, 12));
        JLabel heading = Helper.label(title, gamePallete.bold(23), gamePallete.GOLD);
        heading.setHorizontalAlignment(SwingConstants.LEFT);
        words.add(heading, BorderLayout.NORTH);
        words.add(Helper.textArea(speech, 21), BorderLayout.CENTER);
        speechCard.add(words, BorderLayout.CENTER);
        Helper.stack(column, speechCard, 210, 12);

        JPanel status = Helper.card(new GridLayout(1, 2, 28, 0), 14);
        JPanel drowsy = Helper.clear(new BorderLayout(0, 8));
        drowsy.add(Helper.label("drowsiness", gamePallete.plain(16), gamePallete.WHITE), BorderLayout.NORTH);
        drowsy.add(new DrowsyBar(state.drowsy), BorderLayout.CENTER);
        JPanel trail = Helper.clear(new BorderLayout(0, 8));
        trail.add(Helper.label("walk " + state.walk + " of " + GameState.HOME,
                gamePallete.plain(16), gamePallete.WHITE), BorderLayout.NORTH);
        trail.add(new Trail(state.walk), BorderLayout.CENTER);
        status.add(drowsy);
        status.add(trail);
        Helper.stack(column, status, 88, 18);

        if (who != null) {
            JLabel prompt = Helper.label(state.answered < 0 ? "What is your advice?" : "Your advice",
                    gamePallete.bold(18), gamePallete.WHITE);
            prompt.setHorizontalAlignment(SwingConstants.LEFT);
            Helper.stack(column, prompt, 24, 10);

            for (int i = 0; i < who.choices.length; i++) {
                int index = i;
                Encounter.Advice a = who.choices[i];
                Helper.GameButton b = Helper.maroonButton((i + 1) + ".   " + a.text, 18);
                b.setFont(gamePallete.plain(18));
                b.setHorizontalAlignment(SwingConstants.LEFT);
                if (state.answered < 0) {
                    b.setEnabled(a.needsItem == null || state.count(a.needsItem) > 0);
                    b.addActionListener(e -> {
                        note = state.choose(index);
                        refresh();
                    });
                    shortcut("" + (i + 1), b);
                } else {
                    b.selected = i == state.answered;
                    b.setEnabled(b.selected);
                }
                Helper.stack(column, b, 56, 10);
            }
        }
        if (!note.isEmpty()) {
            Helper.stack(column, Helper.label(note, gamePallete.plain(16), gamePallete.GOLD), 30, 0);
        }
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.weighty = 1;
        column.add(Box.createGlue(), filler);

        JButton walk = Helper.goldButton(state.mustAnswer() ? "give advice to continue" : "walk", 22);
        walk.setPreferredSize(new Dimension(10, 62));
        walk.setEnabled(!state.mustAnswer());
        walk.addActionListener(e -> {
            Helper.playSound("footstep-walk.wav");
            state.walkForward();
            note = "";
            refresh();
        });
        shortcut("ENTER", walk);

        JPanel screen = Helper.clear(new BorderLayout(0, 8));
        screen.add(column, BorderLayout.CENTER);
        screen.add(walk, BorderLayout.SOUTH);
        return screen;
    }

    /** Frame shared by quests, drinks and shop. */
    private JPanel subScreen(String title, JComponent content) {
        JPanel p = Helper.card(new BorderLayout(0, 16), 18);
        JPanel header = Helper.clear(new BorderLayout());
        JButton back = Helper.maroonButton("back", 17);
        back.setPreferredSize(new Dimension(96, 40));
        back.addActionListener(e -> open("walk"));
        shortcut("ESCAPE", back);
        header.add(back, BorderLayout.WEST);
        header.add(Helper.label(title, new Font("Serif", Font.BOLD, 32), gamePallete.GOLD), BorderLayout.CENTER);
        header.add(Box.createHorizontalStrut(96), BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        p.add(Helper.label(note.isEmpty() ? " " : note, gamePallete.plain(17), gamePallete.GOLD), BorderLayout.SOUTH);
        return p;
    }

    private JPanel row(String title, String detail) {
        JPanel r = Helper.card(new BorderLayout(12, 0), 22);
        JPanel text = Helper.clear(new GridLayout(2, 1));
        JLabel t = Helper.label(title, gamePallete.bold(21), gamePallete.WHITE);
        JLabel d = Helper.label(detail, gamePallete.plain(17), gamePallete.WHITE);
        t.setHorizontalAlignment(SwingConstants.LEFT);
        d.setHorizontalAlignment(SwingConstants.LEFT);
        text.add(t);
        text.add(d);
        r.add(text, BorderLayout.CENTER);
        return r;
    }

    /** Three rows of equal height, kept at the top of the screen. */
    private JPanel rows(JPanel... list) {
        JPanel column = Helper.clear(new GridBagLayout());
        for (JPanel r : list) Helper.stack(column, r, 120, 16);
        JPanel holder = Helper.clear(new BorderLayout());
        holder.add(column, BorderLayout.NORTH);
        return holder;
    }

    private JPanel quests() {
        return subScreen("Quests", rows(
                row("Good Neighbor  (+15 coins)", state.goodAdvice >= 3 ? "Completed"
                        : "Give good advice: " + state.goodAdvice + " / 3"),
                row("Cat Friend  (+10 coins)", state.catFriend ? "Completed" : "Be kind to Muning"),
                row("Clear Head  (+20 coins)", state.homeRewarded ? "Completed"
                        : "Get home with drowsiness below 70%")));
    }

    private JPanel drinks() {
        JPanel[] list = new JPanel[3];
        for (int i = 0; i < 3; i++) {
            String name = SHOP_NAMES[i];
            list[i] = row(name + "  x" + state.count(name), SHOP_INFO[i]);
            JButton b = Helper.goldButton("drink", 18);
            b.setPreferredSize(new Dimension(120, 10));
            b.setEnabled(state.count(name) > 0);
            b.addActionListener(e -> {
                state.addItem(name, -1);
                consume(name);
                refresh();
            });
            list[i].add(b, BorderLayout.EAST);
        }
        return subScreen("Drinks", rows(list));
    }

    private JPanel shop() {
        JPanel grid = Helper.clear(new GridLayout(2, 3, 14, 14));
        for (int i = 0; i < SHOP_NAMES.length; i++) {
            String name = SHOP_NAMES[i];
            int price = SHOP_PRICES[i];
            JPanel item = Helper.card(new BorderLayout(0, 10), 16);
            JPanel info = Helper.clear(new GridLayout(3, 1));
            info.add(Helper.label(name, gamePallete.bold(22), gamePallete.WHITE));
            info.add(Helper.label(SHOP_INFO[i], gamePallete.plain(15), gamePallete.WHITE));
            info.add(Helper.label(i < 4 ? "owned: " + state.count(name) : "eat now",
                    gamePallete.plain(15), gamePallete.WHITE));
            item.add(info, BorderLayout.CENTER);
            JButton buy = Helper.goldButton("buy: " + price + " coins", 16);
            buy.setEnabled(state.coins >= price);
            buy.addActionListener(e -> {
                state.coins -= price;
                if (name.equals("Balut") || name.equals("Candy")) {
                    consume(name);
                } else {
                    state.addItem(name, 1);
                    note = "Bought " + name + ".";
                }
                refresh();
            });
            item.add(buy, BorderLayout.SOUTH);
            grid.add(item);
        }
        return subScreen("Shop", grid);
    }

    private void consume(String name) {
        switch (name) {
            case "Tubig":    state.changeDrowsy(-10); break;
            case "Kape":     state.changeDrowsy(-30); break;
            case "Lambanog": state.changeDrowsy(15); state.mood = "Tipsy"; break;
            case "Balut":    state.changeDrowsy(-20); break;
            case "Candy":    state.changeDrowsy(-5); break;
            default:         Helper.log("ITEM", "No effect for " + name);
        }
        note = "You had " + name + ". Drowsiness is now " + state.drowsy + "%.";
    }

    private JPanel ending() {
        String title, story;
        if (state.isAsleep()) {
            title = "Nakatulog ka sa daan!";
            story = "You fell asleep beside the road. Muning is now using you as a bed.";
        } else if (state.karma >= 12) {
            title = "Uwi ng bayani";
            story = "You got home safe, and the whole town is talking about your wise advice.";
        } else if (state.karma >= 0) {
            title = "Nakauwi ka rin";
            story = "You got home. Some neighbors are thankful, others are just confused.";
        } else {
            title = "Pour decisions, talaga";
            story = "You got home, but expect some angry neighbors in the morning.";
        }
        JPanel p = Helper.card(new BorderLayout(0, 24), 60);
        p.add(Helper.label(title, new Font("Serif", Font.BOLD, 38), gamePallete.GOLD), BorderLayout.NORTH);
        p.add(Helper.textArea(story + "\n\nkarma: " + state.karma + "\ncoins: " + state.coins
                + "\ndrowsiness: " + state.drowsy + "%", 21), BorderLayout.CENTER);
        JButton again = Helper.goldButton("play again", 22);
        again.addActionListener(e -> onPlayAgain.run());
        JButton menu = Helper.maroonButton("main menu", 22);
        menu.addActionListener(e -> onQuit.run());
        JPanel buttons = Helper.clear(new GridLayout(1, 2, 14, 0));
        buttons.setPreferredSize(new Dimension(10, 58));
        buttons.add(again);
        buttons.add(menu);
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    /** Twelve lanterns from the banquet to your house. */
    private static class Trail extends JComponent {
        private final int walk;
        Trail(int walk) { this.walk = walk; }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Helper.smooth(g0);
            int y = getHeight() / 2 + 2, left = 14, step = (getWidth() - 28) / (GameState.HOME - 1);
            g.setColor(Helper.alpha(gamePallete.GOLD, 90));
            g.fillRect(left, y - 1, step * (GameState.HOME - 1), 2);
            for (int i = 1; i <= GameState.HOME; i++) {
                int x = left + (i - 1) * step, r = i == walk ? 9 : 5;
                g.setColor(i <= walk ? gamePallete.GOLD : gamePallete.MAROON_DARK);
                if (i == GameState.HOME) {   // the last stop is your house
                    g.fillRect(x - 7, y - 3, 14, 11);
                    g.fillPolygon(new int[]{x - 10, x, x + 10}, new int[]{y - 3, y - 12, y - 3}, 3);
                } else {
                    g.fillOval(x - r, y - r, r * 2, r * 2);
                }
            }
            g.dispose();
        }
    }

    /** The drowsiness meter. */
    private static class DrowsyBar extends JComponent {
        private final int value;
        DrowsyBar(int value) { this.value = value; }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(gamePallete.WHITE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g.setColor(value >= 70 ? gamePallete.DROWSY_DANGER : gamePallete.DROWSY_FILL);
            if (value > 0) g.fillRoundRect(0, 0, getWidth() * value / 100, getHeight(), 14, 14);
            g.setColor(gamePallete.TEXT_DARK);
            g.setFont(gamePallete.bold(20));
            String text = value + "%";
            g.drawString(text, (getWidth() - g.getFontMetrics().stringWidth(text)) / 2, getHeight() / 2 + 7);
        }
    }

    /** Shows portraits/<file>, or draws a simple face if the file is missing. */
    private static class Portrait extends JComponent {
        private final String file, who, mood;

        Portrait(String file, String who, String mood) {
            this.file = file;
            this.who = who;
            this.mood = mood;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 20, 20));
            BufferedImage img = Helper.loadImage("portraits/" + file);
            if (img != null) {
                Helper.drawCover(g, img, w, h);
            } else {
                drawFace(g, w, h);
            }
            g.setColor(gamePallete.GOLD);
            g.setClip(null);
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(1, 1, w - 3, h - 3, 20, 20);
            g.dispose();
        }

        private void drawFace(Graphics2D g, int w, int h) {
            boolean cat = who.equals("cat");
            float hue = (Math.abs(who.hashCode()) % 100) / 100f;
            g.setColor(gamePallete.SKY_BOTTOM);
            g.fillRect(0, 0, w, h);
            g.setColor(Color.getHSBColor(hue, 0.5f, 0.55f));
            g.fillRoundRect(w / 6, h * 68 / 100, w * 2 / 3, h / 2, 40, 40);
            Color skin = cat ? new Color(0xE8964A) : new Color(0xD9A077);
            if (cat) {
                g.setColor(skin);
                g.fillPolygon(new int[]{w / 4, w * 28 / 100, w * 45 / 100}, new int[]{h * 40 / 100, h / 10, h / 4}, 3);
                g.fillPolygon(new int[]{w * 3 / 4, w * 72 / 100, w * 55 / 100}, new int[]{h * 40 / 100, h / 10, h / 4}, 3);
            } else {
                g.setColor(Color.getHSBColor(0.07f, 0.4f, who.startsWith("lola") ? 0.75f : 0.15f));
                g.fillOval(w * 23 / 100, h * 10 / 100, w * 54 / 100, h / 2);
            }
            g.setColor(skin);
            g.fillOval(w * 28 / 100, h * 20 / 100, w * 44 / 100, h * 52 / 100);
            g.setColor(gamePallete.TEXT_DARK);
            g.setStroke(new BasicStroke(3));
            int eyeY = h * 42 / 100;
            if (mood.equals("Tipsy")) {
                g.drawLine(w * 37 / 100, eyeY, w * 45 / 100, eyeY);
                g.drawLine(w * 55 / 100, eyeY, w * 63 / 100, eyeY);
            } else {
                g.fillOval(w * 38 / 100, eyeY - 4, 8, 8);
                g.fillOval(w * 57 / 100, eyeY - 4, 8, 8);
            }
            int x = w * 41 / 100, y = h * 58 / 100, mw = w * 18 / 100;
            if (mood.equals("Cheerful")) g.drawArc(x, y - 8, mw, 14, 180, 180);
            else if (mood.equals("Fierce")) g.drawArc(x, y, mw, 14, 0, 180);
            else g.drawLine(x, y + 2, x + mw, y + 2);
        }
    }
}

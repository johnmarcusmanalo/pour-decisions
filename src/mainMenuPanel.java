import java.awt.*;
import javax.swing.*;

/** Main menu, how to play, settings and about. */
public class mainMenuPanel extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final Runnable onNewGame, onContinue;
    private final JButton startButton = Helper.maroonButton("new game", 25);   // becomes "continue" after a save
    private final JButton eraseButton = Helper.maroonButton("erase saved game", 22);

    public mainMenuPanel(Runnable onNewGame, Runnable onContinue) {
        this.onNewGame = onNewGame;
        this.onContinue = onContinue;
        setLayout(cards);
        add(buildMenu(), "menu");
        add(textPage("how to play",
              "Uuwi ka galing sa salu-salo. Get home in 12 walks.\n\n"
            + "1. When you meet someone, pick one of 3 advices (or press 1, 2, 3).\n"
            + "2. Press walk (or Enter) to move on. Every walk adds 10% drowsiness.\n"
            + "3. At 100% you fall asleep on the road and the game ends.\n"
            + "4. Good advice earns karma and coins. Bad advice costs karma.\n"
            + "5. Buy water or coffee in the shop, then use them in drinks.\n"
            + "6. Muning the cat likes sardines.\n"
            + "7. Press save to keep your progress, then continue it from the menu."), "how");
        add(settingsPage(), "settings");
        add(textPage("about",
              "After a tiring day of serving and helping the community, "
            + "you were invited to a small banquet to celebrate. "
            + "Now you are trying to get home safely. As you walk, "
            + "you encounter people you knew and helped before, "
            + "and they ask you for advice.\n\n"
            + "Made with Java Swing."), "about");
        showMenu();
    }

    /** Shows the menu. The continue button appears only when a save exists. */
    void showMenu() {
        boolean saved = GameState.saveFile().isFile();
        startButton.setText(saved ? "continue" : "new game");
        eraseButton.setVisible(saved);
        revalidate();
        cards.show(this, "menu");
    }

    private JPanel buildMenu() {
        BackgroundPanel page = new BackgroundPanel("menu_bg");
        page.setLayout(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(130, 0, 0, 0));
        JPanel column = Helper.clear(new GridBagLayout());

        Helper.stack(column, Helper.label("Pour Decisions?", gamePallete.bold(58), gamePallete.GOLD), 70, 0);
        Helper.stack(column, Helper.label("a drunk man game", gamePallete.plain(27), gamePallete.GOLD), 36, 114);

        // The first button is "new game", or "continue" once a save exists
        startButton.addActionListener(e -> {
            if (GameState.saveFile().isFile()) onContinue.run();
            else onNewGame.run();
        });
        Helper.stack(column, narrow(startButton), 70, 16);
        menuButton(column, "how to play", () -> cards.show(this, "how"));
        menuButton(column, "settings", () -> cards.show(this, "settings"));
        menuButton(column, "about", () -> cards.show(this, "about"));
        page.add(column, BorderLayout.NORTH);
        return page;
    }

    private void menuButton(JPanel column, String text, Runnable action) {
        JButton b = Helper.maroonButton(text, 25);
        b.addActionListener(e -> action.run());
        Helper.stack(column, narrow(b), 70, 16);
    }

    /** Keeps a button 432 px wide and centered, while the title can use the full width. */
    private JPanel narrow(JComponent c) {
        JPanel p = Helper.clear(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(0, 296, 0, 296));
        p.add(c);
        return p;
    }

    private JPanel page(String title, JComponent content) {
        BackgroundPanel page = new BackgroundPanel("menu_bg");
        page.setLayout(new BorderLayout(0, 24));
        page.setBorder(BorderFactory.createEmptyBorder(60, 130, 60, 130));
        page.add(Helper.label(title, gamePallete.bold(40), gamePallete.GOLD), BorderLayout.NORTH);
        page.add(content, BorderLayout.CENTER);

        JButton back = Helper.maroonButton("back", 22);
        back.setPreferredSize(new Dimension(210, 58));
        back.addActionListener(e -> showMenu());
        JPanel south = Helper.clear(new FlowLayout());
        south.add(back);
        page.add(south, BorderLayout.SOUTH);
        return page;
    }

    private JPanel textPage(String title, String text) {
        JPanel box = Helper.card(new BorderLayout(), 36);
        box.add(Helper.textArea(text, 21));
        return page(title, box);
    }

    private JPanel settingsPage() {
        JPanel box = Helper.card(new GridBagLayout(), 40);
        String[] names = {"music", "sound effects", "debug log"};
        for (int i = 0; i < names.length; i++) {
            int which = i;
            JButton b = Helper.maroonButton("", 22);
            Runnable refresh = () -> {
                boolean on = which == 0 ? Helper.musicOn : which == 1 ? Helper.sfxOn : Helper.DEBUG;
                b.setText(names[which] + ": " + (on ? "on" : "off"));
            };
            b.addActionListener(e -> {
                if (which == 0) { Helper.musicOn = !Helper.musicOn; Helper.updateMusic(); }
                else if (which == 1) Helper.sfxOn = !Helper.sfxOn;
                else Helper.DEBUG = !Helper.DEBUG;
                refresh.run();
            });
            refresh.run();
            Helper.stack(box, b, 64, 16);
        }
        eraseButton.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Erase your saved game? This cannot be undone.",
                    "Erase saved game", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                GameState.saveFile().delete();
                showMenu();
                cards.show(this, "settings");
            }
        });
        Helper.stack(box, eraseButton, 64, 16);
        return page("settings", box);
    }
}

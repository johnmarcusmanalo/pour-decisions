import java.awt.*;
import javax.swing.*;

public class mainMenuPanel extends JPanel {

    private final CardLayout menuCardLayout = new CardLayout();
    private final JPanel overlayContainer = new JPanel(menuCardLayout);
    private JPanel firstRowPanel;

    private final Runnable onStartNewGame;
    private final Runnable onContinueGame;

    public mainMenuPanel(Runnable onStartNewGame, Runnable onContinueGame) {
        this.onStartNewGame = onStartNewGame;
        this.onContinueGame = onContinueGame;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(Helper.WIN_W, Helper.WIN_H));

        pnlBg bgPanel = new pnlBg("backgrounds/menu_bg.jpeg", Helper.WIN_W, Helper.WIN_H);
        bgPanel.setLayout(new GridBagLayout());

        overlayContainer.setOpaque(false);
        overlayContainer.add(buildHomeView(), "HOME");
        overlayContainer.add(buildHowToPlayView(), "HOW_TO_PLAY");
        overlayContainer.add(buildSettingsView(), "SETTINGS");
        overlayContainer.add(buildAboutView(), "ABOUT");

        bgPanel.add(overlayContainer);
        add(bgPanel, BorderLayout.CENTER);
    }

    public void refreshMenuState() {
        refreshFirstRow();
        menuCardLayout.show(overlayContainer, "HOME");
    }

    
    private JPanel buildHomeView() {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        Helper.applyDebugBorder(wrapper, Color.GREEN);

        JLabel lblTitle = Helper.createLabel("Pour Decisions?", 54, Font.BOLD, gamePallete.TEXT_TITLES, SwingConstants.CENTER);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = Helper.createLabel("a drunk man game", 18, Font.ITALIC, gamePallete.TEXT_TITLES, SwingConstants.CENTER);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 4-Row Vertical Stack - Main Menu Buttons
        JPanel stack = new JPanel(new GridLayout(4, 1, 0, Helper.GAP));
        stack.setOpaque(false);
        stack.setPreferredSize(new Dimension(360, 230));
        stack.setMaximumSize(new Dimension(360, 230));

        firstRowPanel = new JPanel(new GridLayout(1, 1));
        firstRowPanel.setOpaque(false);
        refreshFirstRow();

        JButton btnHow = Helper.createStyledButton("how to play", false);
        btnHow.addActionListener(e -> menuCardLayout.show(overlayContainer, "HOW_TO_PLAY"));

        JButton btnSettings = Helper.createStyledButton("settings", false);
        btnSettings.addActionListener(e -> menuCardLayout.show(overlayContainer, "SETTINGS"));

        JButton btnAbout = Helper.createStyledButton("about", false);
        btnAbout.addActionListener(e -> menuCardLayout.show(overlayContainer, "ABOUT"));

        stack.add(firstRowPanel);
        stack.add(btnHow);
        stack.add(btnSettings);
        stack.add(btnAbout);

        wrapper.add(lblTitle);
        wrapper.add(Box.createVerticalStrut(4));
        wrapper.add(lblSub);
        wrapper.add(Box.createVerticalStrut(95));
        wrapper.add(stack);

        return wrapper;
    }

    private void refreshFirstRow() {
        if (firstRowPanel == null) return;
        firstRowPanel.removeAll();

        if (Helper.activeRunState != null) {
            firstRowPanel.setLayout(new GridLayout(1, 2, Helper.GAP, 0));
            JButton btnNew = Helper.createStyledButton("new game", false);
            JButton btnContinue = Helper.createStyledButton("continue", false);

            btnNew.addActionListener(e -> onStartNewGame.run());
            btnContinue.addActionListener(e -> onContinueGame.run());

            firstRowPanel.add(btnNew);
            firstRowPanel.add(btnContinue);
        } else {
            firstRowPanel.setLayout(new GridLayout(1, 1));
            JButton btnNew = Helper.createStyledButton("new game", false);
            btnNew.addActionListener(e -> onStartNewGame.run());
            firstRowPanel.add(btnNew);
        }

        firstRowPanel.revalidate();
        firstRowPanel.repaint();
    }

    private JPanel buildHowToPlayView() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        JLabel header = Helper.createLabel("how to play", 32, Font.BOLD, gamePallete.TEXT_TITLES, SwingConstants.CENTER);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel box = Helper.createMaroonBox(new BorderLayout(), 24);
        box.setPreferredSize(new Dimension(680, 340));
        box.setMaximumSize(new Dimension(680, 340));

        JTextArea rules = new JTextArea(
                "• Take 12 night walks across Brgy. Di Makita (walk: 1 / 12).\n\n" +
                "• Meet neighbors in need and pick 1 of 3 advice choices.\n\n" +
                "• Good advice boosts Karma & Mood—and completes Quests.\n\n" +
                "• Since you refuse payment beyond 'thank you,' grateful townsfolk\n" +
                "  reward you with drinks! Watch your Drowsiness Bar (0% - 100%).\n\n" +
                "• Use Drinks (like Kape Barako or Tubig) or visit the Shop to stay awake!"
        );

        rules.setEditable(false);
        rules.setOpaque(false);
        rules.setForeground(Color.WHITE);
        rules.setFont(new Font("Arial", Font.PLAIN, 17));
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        box.add(rules, BorderLayout.CENTER);

        JButton btnBack = Helper.createStyledButton("back", false);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.setMaximumSize(new Dimension(200, 44));
        btnBack.addActionListener(e -> menuCardLayout.show(overlayContainer, "HOME"));

        container.add(header);
        container.add(Box.createVerticalStrut(16));
        container.add(box);
        container.add(Box.createVerticalStrut(18));
        container.add(btnBack);
        return container;
    }


    // For Settings
    private JPanel buildSettingsView() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        JLabel header = Helper.createLabel("settings", 32, Font.BOLD, gamePallete.TEXT_TITLES, SwingConstants.CENTER);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel stack = new JPanel(new GridLayout(3, 1, 0, Helper.GAP));
        stack.setOpaque(false);
        stack.setPreferredSize(new Dimension(420, 170));
        stack.setMaximumSize(new Dimension(420, 170));

        JButton btnMusic = Helper.createStyledButton("Music / Night Ambience: ON", false);
        btnMusic.addActionListener(e -> {
            Helper.musicEnabled = !Helper.musicEnabled;
            btnMusic.setText("Music / Night Ambience: " + (Helper.musicEnabled ? "ON" : "OFF"));
            if (Helper.musicEnabled) Helper.playBGM("sounds/night_bgm.wav");
            else Helper.stopBGM();
        });

        JButton btnSfx = Helper.createStyledButton("Button Click SFX: ON", false);
        btnSfx.addActionListener(e -> {
            Helper.sfxEnabled = !Helper.sfxEnabled;
            btnSfx.setText("Button Click SFX: " + (Helper.sfxEnabled ? "ON" : "OFF"));
        });

        JButton btnSlur = Helper.createStyledButton("Slurred Words (High Drowsiness): ON", false);
        btnSlur.addActionListener(e -> {
            Helper.slurredTextEnabled = !Helper.slurredTextEnabled;
            btnSlur.setText("Slurred Words (High Drowsiness): " + (Helper.slurredTextEnabled ? "ON" : "OFF"));
        });

        stack.add(btnMusic);
        stack.add(btnSfx);
        stack.add(btnSlur);

        JButton btnBack = Helper.createStyledButton("back", false);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.setMaximumSize(new Dimension(200, 44));
        btnBack.addActionListener(e -> menuCardLayout.show(overlayContainer, "HOME"));

        container.add(header);
        container.add(Box.createVerticalStrut(24));
        container.add(stack);
        container.add(Box.createVerticalStrut(24));
        container.add(btnBack);
        return container;
    }

    private JPanel buildAboutView() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        JLabel header = Helper.createLabel("about", 32, Font.BOLD, gamePallete.TEXT_TITLES, SwingConstants.CENTER);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel box = Helper.createMaroonBox(new BorderLayout(), 24);
        box.setPreferredSize(new Dimension(680, 340));
        box.setMaximumSize(new Dimension(680, 340));

        JTextArea lore = new JTextArea(
                "POUR DECISIONS? — Brgy. Di Makita\n\n" +
                "Everyone in town knows him—not as a drunkard, but as the guy who\n" +
                "never says no when a neighbor needs a hand. Because he stubbornly\n" +
                "refuses coins or favors and only ever asks for a simple 'thank you,'\n" +
                "the townsfolk found their own way to repay him: one bottle at a time.\n\n" +
                "Can you survive all 12 walks through the night without passing out?"
        );

        lore.setEditable(false);
        lore.setOpaque(false);
        lore.setForeground(Color.WHITE);
        lore.setFont(new Font("Arial", Font.PLAIN, 17));
        lore.setLineWrap(true);
        lore.setWrapStyleWord(true);
        box.add(lore, BorderLayout.CENTER);

        JButton btnBack = Helper.createStyledButton("back", false);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.setMaximumSize(new Dimension(200, 44));
        btnBack.addActionListener(e -> menuCardLayout.show(overlayContainer, "HOME"));

        container.add(header);
        container.add(Box.createVerticalStrut(16));
        container.add(box);
        container.add(Box.createVerticalStrut(18));
        container.add(btnBack);
        return container;
    }
}
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class gameplayPanel extends JPanel {

    private final Runnable onQuitToMenu;

    // Sidebar labels
    private JLabel lblKarma;
    private JLabel lblCoins;

    // Right panel CardLayout: ENCOUNTER | QUESTS | DRINKS | SHOP
    private final CardLayout rightCards = new CardLayout();
    private final JPanel rightCardHost = new JPanel(rightCards);

    // Encounter components
    private JLabel lblNpcPortrait;
    private JLabel lblEncounterText;
    private JProgressBar drowsinessBar;
    private JLabel lblMoodValue;
    private JLabel lblWalkCounter;
    private JButton btnWalk;
    private final JButton[] adviceButtons = new JButton[3];

    // Dynamic sub-view containers
    private JPanel questsListPanel;
    private JPanel drinksListPanel;
    private JPanel shopGridPanel;

    private boolean adviceChosenThisWalk = false;

    // Sample Encounters for the 12-walk loop
    private static class Encounter {
        String npcName;
        String portraitPath;
        String dialogue;
        String[] choices;
        int[] karmaDelta;
        int[] drowsyDelta;
        String[] moodAfter;

        Encounter(String npcName, String portraitPath, String dialogue,
                  String[] choices, int[] karmaDelta, int[] drowsyDelta, String[] moodAfter) {
            this.npcName = npcName;
            this.portraitPath = portraitPath;
            this.dialogue = dialogue;
            this.choices = choices;
            this.karmaDelta = karmaDelta;
            this.drowsyDelta = drowsyDelta;
            this.moodAfter = moodAfter;
        }
    }

    private final List<Encounter> encounters = new ArrayList<>();

    public gameplayPanel(Runnable onQuitToMenu) {
        this.onQuitToMenu = onQuitToMenu;
        seedSampleEncounters();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(Helper.WIN_W, Helper.WIN_H));

        // Background wrapper
        pnlBg bg = new pnlBg("backgrounds/newgame_bg.jpeg", Helper.WIN_W, Helper.WIN_H);
        bg.setLayout(new BorderLayout());

        bg.add(buildLeftSidebar(), BorderLayout.WEST);
        bg.add(buildRightMainArea(), BorderLayout.CENTER);

        add(bg, BorderLayout.CENTER);
    }

    private void seedSampleEncounters() {
        encounters.add(new Encounter(
                "Aling Nena", "portraits/aling_nena.jpeg",
                "Aling Nena: gusto ko na isara ang tindahan ko, pero paano na ako...",
                new String[]{
                        "Tulungan kita magligpit bago ako umuwi!",
                        "Buksan mo pa ng isang oras, baka may bumili.",
                        "Isara mo na, bukas na ulit ang benta!"
                },
                new int[]{10, -5, 5},
                new int[]{15, 0, 5},
                new String[]{"Happy", "Neutral", "Cheerful"}
        ));
        encounters.add(new Encounter(
                "Mang Tomas", "portraits/mang_tomas.jpeg",
                "Mang Tomas: Ang dilim sa tulay ng Brgy. Di Makita, baka madulas ako.",
                new String[]{
                        "Hatid na kita hanggang kanto, Tay!",
                        "Dahan-dahan lang sa paglakad, Mang Tomas.",
                        "Magkape muna tayo bago ka tumawid."
                },
                new int[]{10, 0, 5},
                new int[]{15, 0, -10},
                new String[]{"Warm", "Neutral", "Alert"}
        ));
        encounters.add(new Encounter(
                "Elara", "portraits/elara.jpeg",
                "Elara: Nakakapagod mag-aral buong gabi, parang gusto ko na sumuko.",
                new String[]{
                        "Kaya mo 'yan! Pahinga ka muna saglit tapos laban ulit.",
                        "Beer, tapos review, kaya mo 'yan!",
                        "Huminga ka nang malalim, malapit ka na matapos."
                },
                new int[]{10, -10, 10},
                new int[]{10, 25, 5},
                new String[]{"Inspired", "Deep-thinking", "Calm"}
        ));
    }

    private JPanel buildLeftSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(Helper.SIDEBAR_W, Helper.WIN_H));
        sidebar.setBackground(gamePallete.PANEL_SURFACE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, gamePallete.PANEL_BORDER));
        Helper.applyDebugBorder(sidebar, Color.MAGENTA);

        JLabel lblPlayer = Helper.createLabel("player", 18, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        lblPlayer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPortrait = new JLabel(Helper.getPortrait("portraits/player_neutral.jpg", 150, 150));
        lblPortrait.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPortrait.setBorder(BorderFactory.createLineBorder(gamePallete.PANEL_BORDER, 1));

        lblKarma = Helper.createLabel("karma: 0", 17, Font.BOLD, Color.WHITE, SwingConstants.LEFT);
        lblCoins = Helper.createLabel("coins: 20", 17, Font.BOLD, Color.WHITE, SwingConstants.LEFT);

        JPanel statsBox = new JPanel(new GridLayout(2, 1, 0, 4));
        statsBox.setOpaque(false);
        statsBox.setMaximumSize(new Dimension(160, 55));
        statsBox.add(lblKarma);
        statsBox.add(lblCoins);

        JPanel navStack = new JPanel(new GridLayout(3, 1, 0, 10));
        navStack.setOpaque(false);
        navStack.setMaximumSize(new Dimension(170, 145));

        JButton btnQuests = Helper.createStyledButton("quests", true);
        btnQuests.addActionListener(e -> {
            refreshQuestsView();
            rightCards.show(rightCardHost, "QUESTS");
        });

        JButton btnDrinks = Helper.createStyledButton("drinks", true);
        btnDrinks.addActionListener(e -> {
            refreshDrinksView();
            rightCards.show(rightCardHost, "DRINKS");
        });

        JButton btnShop = Helper.createStyledButton("shop", true);
        btnShop.addActionListener(e -> {
            refreshShopView();
            rightCards.show(rightCardHost, "SHOP");
        });

        navStack.add(btnQuests);
        navStack.add(btnDrinks);
        navStack.add(btnShop);

        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(lblPlayer);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(lblPortrait);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(statsBox);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(navStack);

        return sidebar;
    }

    private JPanel buildRightMainArea() {
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setOpaque(false);

        // Top Bar: quit | small town | save
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setPreferredSize(new Dimension(0, Helper.TOPBAR_H));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 16, 4, 16));
        Helper.applyDebugBorder(topBar, Color.YELLOW);

        JButton btnQuit = Helper.createStyledButton("quit", false);
        btnQuit.setPreferredSize(new Dimension(85, 30));
        btnQuit.addActionListener(e -> onQuitToMenu.run()); // activeRunState stays in memory for Continue!

        JLabel lblLocation = Helper.createLabel("small town", 18, Font.BOLD, Color.WHITE, SwingConstants.CENTER);

        JButton btnSave = Helper.createStyledButton("save", false);
        btnSave.setPreferredSize(new Dimension(85, 30));
        btnSave.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Progress saved in session! You can quit and hit Continue anytime.",
                "Pour Decisions",
                JOptionPane.INFORMATION_MESSAGE
        ));

        topBar.add(btnQuit, BorderLayout.WEST);
        topBar.add(lblLocation, BorderLayout.CENTER);
        topBar.add(btnSave, BorderLayout.EAST);

        // Right Card Views
        rightCardHost.setOpaque(false);
        rightCardHost.setBorder(BorderFactory.createEmptyBorder(10, 18, 18, 18));
        rightCardHost.add(buildEncounterCard(), "ENCOUNTER");
        rightCardHost.add(buildSubViewCard("Quests", "QUESTS"), "QUESTS");
        rightCardHost.add(buildSubViewCard("Drinks", "DRINKS"), "DRINKS");
        rightCardHost.add(buildSubViewCard("Shop", "SHOP"), "SHOP");

        rightArea.add(topBar, BorderLayout.NORTH);
        rightArea.add(rightCardHost, BorderLayout.CENTER);
        return rightArea;
    }

    private JPanel buildEncounterCard() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // 1. Encounter Box
        JPanel encounterBox = Helper.createMaroonBox(new BorderLayout(16, 0), 16);
        encounterBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        lblNpcPortrait = new JLabel(Helper.getPortrait("portraits/aling_nena.png", 105, 105));
        lblNpcPortrait.setBorder(BorderFactory.createLineBorder(gamePallete.PANEL_BORDER, 2));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel lblEncHeader = Helper.createLabel("you encountered", 17, Font.BOLD, Color.WHITE, SwingConstants.LEFT);
        lblEncounterText = Helper.createLabel("", 15, Font.PLAIN, Color.WHITE, SwingConstants.LEFT);

        textCol.add(lblEncHeader);
        textCol.add(Box.createVerticalStrut(8));
        textCol.add(lblEncounterText);

        encounterBox.add(lblNpcPortrait, BorderLayout.WEST);
        encounterBox.add(textCol, BorderLayout.CENTER);

        // 2. Drowsiness Bar + Mood Row
        JPanel statusRow = new JPanel(new GridLayout(1, 2, Helper.GAP, 0));
        statusRow.setOpaque(false);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel drowsyBox = Helper.createMaroonBox(new BorderLayout(0, 6), 10);
        JLabel lblDrowsyTitle = Helper.createLabel("drowsiness bar", 15, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        drowsinessBar = new JProgressBar(0, 100);
        drowsinessBar.setStringPainted(true);
        drowsinessBar.setFont(new Font("Arial", Font.BOLD, 16));
        drowsinessBar.setForeground(gamePallete.PANEL_BORDER);
        drowsyBox.add(lblDrowsyTitle, BorderLayout.NORTH);
        drowsyBox.add(drowsinessBar, BorderLayout.CENTER);

        JPanel moodBox = Helper.createMaroonBox(new BorderLayout(0, 6), 10);
        JLabel lblMoodTitle = Helper.createLabel("mood", 15, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        lblMoodValue = Helper.createLabel("Neutral", 20, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        moodBox.add(lblMoodTitle, BorderLayout.NORTH);
        moodBox.add(lblMoodValue, BorderLayout.CENTER);

        statusRow.add(drowsyBox);
        statusRow.add(moodBox);

        // 3. Walk Counter + Walk Button Row
        JPanel walkRow = new JPanel(new GridLayout(1, 2, Helper.GAP, 0));
        walkRow.setOpaque(false);
        walkRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel walkCounterBox = Helper.createMaroonBox(new BorderLayout(), 6);
        lblWalkCounter = Helper.createLabel("walk: 1 / 12", 16, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        walkCounterBox.add(lblWalkCounter, BorderLayout.CENTER);

        btnWalk = Helper.createStyledButton("walk", false);
        btnWalk.addActionListener(e -> advanceWalk());

        walkRow.add(walkCounterBox);
        walkRow.add(btnWalk);

        // 4. Three Advice Buttons
        JPanel adviceStack = new JPanel(new GridLayout(3, 1, 0, 10));
        adviceStack.setOpaque(false);
        adviceStack.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            adviceButtons[i] = Helper.createStyledButton("advice", false);
            adviceButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            adviceButtons[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(gamePallete.BUTTON_BORDERS, 2),
                    BorderFactory.createEmptyBorder(6, 14, 6, 14)
            ));
            adviceButtons[i].addActionListener(e -> selectAdvice(idx));
            adviceStack.add(adviceButtons[i]);
        }

        panel.add(encounterBox);
        panel.add(Box.createVerticalStrut(14));
        panel.add(statusRow);
        panel.add(Box.createVerticalStrut(14));
        panel.add(walkRow);
        panel.add(Box.createVerticalStrut(14));
        panel.add(adviceStack);

        return panel;
    }

    private JPanel buildSubViewCard(String title, String type) {
        JPanel card = Helper.createMaroonBox(new BorderLayout(0, 14), 16);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JButton btnBack = Helper.createStyledButton("back", false);
        btnBack.setPreferredSize(new Dimension(80, 34));
        btnBack.addActionListener(e -> {
            refreshHUD();
            rightCards.show(rightCardHost, "ENCOUNTER");
        });

        JLabel lblTitle = Helper.createLabel(title, 22, Font.BOLD, Color.WHITE, SwingConstants.CENTER);
        headerRow.add(btnBack, BorderLayout.WEST);
        headerRow.add(lblTitle, BorderLayout.CENTER);

        card.add(headerRow, BorderLayout.NORTH);

        if ("QUESTS".equals(type)) {
            questsListPanel = new JPanel(new GridLayout(3, 1, 0, 12));
            questsListPanel.setOpaque(false);
            card.add(questsListPanel, BorderLayout.CENTER);
        } else if ("DRINKS".equals(type)) {
            drinksListPanel = new JPanel(new GridLayout(3, 1, 0, 12));
            drinksListPanel.setOpaque(false);
            card.add(drinksListPanel, BorderLayout.CENTER);
        } else if ("SHOP".equals(type)) {
            shopGridPanel = new JPanel(new GridLayout(2, 3, 12, 12));
            shopGridPanel.setOpaque(false);
            card.add(shopGridPanel, BorderLayout.CENTER);
        }

        return card;
    }

    // =========================================================================
    // GAMEPLAY LOOP LOGIC
    // =========================================================================
    public void loadFromActiveRun() {
        adviceChosenThisWalk = false;
        rightCards.show(rightCardHost, "ENCOUNTER");
        refreshHUD();
    }

    private void refreshHUD() {
        Helper.RunState state = Helper.activeRunState;
        if (state == null) return;

        lblKarma.setText("karma: " + state.karma);
        lblCoins.setText("coins: " + state.coins);
        drowsinessBar.setValue(state.drowsiness);
        drowsinessBar.setString(state.drowsiness + "%");
        lblMoodValue.setText(state.mood);
        lblWalkCounter.setText("walk: " + state.walk + " / " + state.maxWalks);

        Encounter enc = encounters.get(state.encounterIndex % encounters.size());
        lblNpcPortrait.setIcon(Helper.getPortrait(enc.portraitPath, 105, 105));
        lblEncounterText.setText("<html><body style='width: 430px;'>" + enc.dialogue + "</body></html>");

        for (int i = 0; i < 3; i++) {
            String formatted = Helper.formatAdviceText(enc.choices[i], state.drowsiness);
            adviceButtons[i].setText(formatted);
            adviceButtons[i].setEnabled(!adviceChosenThisWalk);
        }

        btnWalk.setEnabled(adviceChosenThisWalk);
    }

    private void selectAdvice(int choiceIndex) {
        Helper.RunState state = Helper.activeRunState;
        if (state == null || adviceChosenThisWalk) return;

        Encounter enc = encounters.get(state.encounterIndex % encounters.size());
        state.karma += enc.karmaDelta[choiceIndex];
        state.drowsiness = Math.max(0, Math.min(100, state.drowsiness + enc.drowsyDelta[choiceIndex]));
        state.mood = enc.moodAfter[choiceIndex];
        adviceChosenThisWalk = true;

        // Reward alcohol for helping on positive advice!
        if (enc.karmaDelta[choiceIndex] > 0) {
            state.drinks.put("Lambanog Shot", state.drinks.get("Lambanog Shot") + 1);
            lblEncounterText.setText("<html><body style='width: 430px;'>" + enc.npcName +
                    ": Salamat talaga! Eto, tanggapin mo 'tong Lambanog Shot! (+1 Drink)</body></html>");
        }

        if (state.drowsiness >= 100) {
            JOptionPane.showMessageDialog(this,
                    "You got too drowsy and fell asleep on the bridge of Brgy. Di Makita! Game Over.",
                    "Passed Out!", JOptionPane.WARNING_MESSAGE);
            Helper.activeRunState = null;
            onQuitToMenu.run();
            return;
        }

        refreshHUD();
    }

    private void advanceWalk() {
        Helper.RunState state = Helper.activeRunState;
        if (state == null) return;

        if (state.walk >= state.maxWalks) {
            JOptionPane.showMessageDialog(this,
                    "You survived all 12 walks! Final Karma: " + state.karma + " | Mood: " + state.mood,
                    "Night Complete!", JOptionPane.INFORMATION_MESSAGE);
            Helper.activeRunState = null;
            onQuitToMenu.run();
            return;
        }

        state.walk++;
        state.encounterIndex++;
        adviceChosenThisWalk = false;
        refreshHUD();
    }

    private void refreshQuestsView() {
        questsListPanel.removeAll();
        Helper.RunState state = Helper.activeRunState;
        for (Helper.QuestItem q : state.quests) {
            JPanel slot = Helper.createMaroonBox(new BorderLayout(10, 0), 12);
            JLabel lbl = Helper.createLabel("<html><b>" + q.title + "</b><br>" + q.rewardText + "</html>",
                    14, Font.PLAIN, Color.WHITE, SwingConstants.LEFT);
            slot.add(lbl, BorderLayout.CENTER);
            questsListPanel.add(slot);
        }
        questsListPanel.revalidate();
        questsListPanel.repaint();
    }

    private void refreshDrinksView() {
        drinksListPanel.removeAll();
        Helper.RunState state = Helper.activeRunState;

        addDrinkRow("Kape Barako", "-25% Drowsiness | Mood: Alert", -25, "Alert", state);
        addDrinkRow("Lambanog Shot", "+20% Drowsiness | Mood: Tipsy", 20, "Tipsy", state);
        addDrinkRow("Ice-Cold Tubig", "-10% Drowsiness | Mood: Neutral", -10, "Neutral", state);

        drinksListPanel.revalidate();
        drinksListPanel.repaint();
    }

    private void addDrinkRow(String name, String desc, int drowsyDelta, String newMood, Helper.RunState state) {
        int qty = state.drinks.getOrDefault(name, 0);
        JPanel slot = Helper.createMaroonBox(new BorderLayout(10, 0), 12);

        JLabel lbl = Helper.createLabel("<html><b>" + name + " (x" + qty + ")</b><br>" + desc + "</html>",
                14, Font.PLAIN, Color.WHITE, SwingConstants.LEFT);

        JButton btnUse = Helper.createStyledButton("Use", true);
        btnUse.setPreferredSize(new Dimension(90, 36));
        btnUse.setEnabled(qty > 0);
        btnUse.addActionListener(e -> {
            state.drinks.put(name, qty - 1);
            state.drowsiness = Math.max(0, Math.min(100, state.drowsiness + drowsyDelta));
            state.mood = newMood;
            refreshHUD();
            refreshDrinksView();
        });

        slot.add(lbl, BorderLayout.CENTER);
        slot.add(btnUse, BorderLayout.EAST);
        drinksListPanel.add(slot);
    }

    private void refreshShopView() {
        shopGridPanel.removeAll();
        Helper.RunState state = Helper.activeRunState;

        String[] names = {"Kape Barako", "Ice-Cold Tubig", "Lambanog Shot", "Pandesal", "Buko Juice", "Ginger Tea"};
        int[] costs = {10, 5, 15, 8, 12, 10};
        String[] mapKey = {"Kape Barako", "Ice-Cold Tubig", "Lambanog Shot", "Ice-Cold Tubig", "Kape Barako", "Kape Barako"};

        for (int i = 0; i < 6; i++) {
            final String itemName = names[i];
            final int cost = costs[i];
            final String invKey = mapKey[i];

            JPanel card = Helper.createMaroonBox(new BorderLayout(0, 8), 10);
            JLabel lbl = Helper.createLabel("<html><center><b>" + itemName + "</b><br>" + cost + " Coins</center></html>",
                    14, Font.PLAIN, Color.WHITE, SwingConstants.CENTER);

            JButton btnBuy = Helper.createStyledButton("Buy", true);
            btnBuy.setEnabled(state.coins >= cost);
            btnBuy.addActionListener(e -> {
                state.coins -= cost;
                state.drinks.put(invKey, state.drinks.getOrDefault(invKey, 0) + 1);
                refreshHUD();
                refreshShopView();
            });

            card.add(lbl, BorderLayout.CENTER);
            card.add(btnBuy, BorderLayout.SOUTH);
            shopGridPanel.add(card);
        }

        shopGridPanel.revalidate();
        shopGridPanel.repaint();
    }
}
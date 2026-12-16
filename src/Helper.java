import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.*;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.Border;

public final class Helper {

    private Helper() {}

    // =========================================================================
    // 1. LAYOUT CONSTANTS & DEBUG FLAG
    // =========================================================================
    public static final boolean DEBUG_LAYOUT = false; // Set true to inspect panel borders
    public static final int WIN_W = 1024;
    public static final int WIN_H = 800;
    public static final int SIDEBAR_W = 240;
    public static final int TOPBAR_H = 44;
    public static final int GAP = 12;

    // =========================================================================
    // 2. SETTINGS & SESSION STATE (quit -> continue)
    // =========================================================================
    public static boolean musicEnabled = true;
    public static boolean sfxEnabled = true;
    public static boolean slurredTextEnabled = true;

    public static RunState activeRunState = null; // Non-null when a run is active/paused

    public static class RunState {
        public int walk = 1;
        public final int maxWalks = 12;
        public int karma = 0;
        public int coins = 20;
        public int drowsiness = 0; // 0 to 100
        public String mood = "Neutral";
        public int encounterIndex = 0;

        public final Map<String, Integer> drinks = new LinkedHashMap<>();
        public final java.util.List<QuestItem> quests = new ArrayList<>();

        public RunState() {
            drinks.put("Kape Barako", 1);
            drinks.put("Lambanog Shot", 0);
            drinks.put("Ice-Cold Tubig", 2);

            quests.add(new QuestItem("Help Aling Nena close her sari-sari store", "Reward: Lambanog Shot", false));
            quests.add(new QuestItem("Walk Mang Tomas safely past the bridge", "Reward: Kape Barako", false));
            quests.add(new QuestItem("Listen to Elara's late-night rant", "Reward: Lambanog Shot", false));
        }
    }

    public static class QuestItem {
        public String title;
        public String rewardText;
        public boolean completed;

        public QuestItem(String title, String rewardText, boolean completed) {
            this.title = title;
            this.rewardText = rewardText;
            this.completed = completed;
        }
    }

    // =========================================================================
    // 3. UI STYLING & REUSABLE BUILDERS
    // =========================================================================
    public static JPanel createMaroonBox(LayoutManager layout, int padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(gamePallete.PANEL_SURFACE);
        panel.setOpaque(true);
        Border goldLine = BorderFactory.createLineBorder(gamePallete.PANEL_BORDER, 2);
        Border innerPad = BorderFactory.createEmptyBorder(padding, padding, padding, padding);
        panel.setBorder(BorderFactory.createCompoundBorder(goldLine, innerPad));
        applyDebugBorder(panel, Color.CYAN);
        return panel;
    }

    public static JButton createStyledButton(String text, boolean lightStyle) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (lightStyle) {
            btn.setBackground(Color.WHITE);
            btn.setForeground(gamePallete.PANEL_SURFACE);
            btn.setBorder(BorderFactory.createLineBorder(gamePallete.BUTTON_BORDERS, 2));
        } else {
            btn.setBackground(gamePallete.PANEL_SURFACE);
            btn.setForeground(gamePallete.TEXT_BUTTONS);
            btn.setBorder(BorderFactory.createLineBorder(gamePallete.BUTTON_BORDERS, 2));
        }

        btn.addActionListener(e -> playClickSFX());
        return btn;
    }

    public static JLabel createLabel(String text, int size, int style, Color color, int align) {
        JLabel lbl = new JLabel(text, align);
        lbl.setFont(new Font("Arial", style, size));
        lbl.setForeground(color);
        return lbl;
    }

    public static void applyDebugBorder(JComponent comp, Color debugColor) {
        if (DEBUG_LAYOUT) {
            comp.setBorder(BorderFactory.createLineBorder(debugColor, 2));
        }
    }

    // =========================================================================
    // 4. SOUND HELPERS (BGM LOOP & BUTTON SFX)
    // =========================================================================
    private static Clip bgmClip;

    public static void playBGM(String wavPath) {
        stopBGM();
        if (!musicEnabled) return;
        try {
            AudioInputStream stream = loadAudioStream(wavPath);
            if (stream == null) return;
            bgmClip = AudioSystem.getClip();
            bgmClip.open(stream);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ignored) {
            // Safe fallback if audio file is not yet added
        }
    }

    public static void stopBGM() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
            bgmClip = null;
        }
    }

    public static void playClickSFX() {
        if (!sfxEnabled) return;
        try {
            AudioInputStream stream = loadAudioStream("sounds/click.wav");
            if (stream == null) return;
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            clip.start();
        } catch (Exception ignored) {
            // Safe fallback if click.wav is missing
        }
    }

    private static AudioInputStream loadAudioStream(String path) {
        try {
            URL url = Helper.class.getResource("/" + path);
            if (url != null) return AudioSystem.getAudioInputStream(url);
            File f = new File(path);
            if (f.exists()) return AudioSystem.getAudioInputStream(f);
        } catch (Exception ignored) {}
        return null;
    }

    // =========================================================================
    // 5. NPC & PLAYER PORTRAIT LOADER / CACHE
    // =========================================================================
    private static final Map<String, ImageIcon> portraitCache = new HashMap<>();

    public static ImageIcon getPortrait(String path, int w, int h) {
        String key = path + "_" + w + "x" + h;
        if (portraitCache.containsKey(key)) {
            return portraitCache.get(key);
        }
        try {
            BufferedImage img = null;
            URL url = Helper.class.getResource("/" + path);
            if (url != null) {
                img = ImageIO.read(url);
            } else {
                File f = new File(path);
                if (f.exists()) img = ImageIO.read(f);
            }
            if (img != null) {
                Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(scaled);
                portraitCache.put(key, icon);
                return icon;
            }
        } catch (Exception ignored) {}

        // Clean fallback placeholder icon if portrait image is missing
        BufferedImage placeholder = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = placeholder.createGraphics();
        g.setColor(new Color(45, 25, 30));
        g.fillRect(0, 0, w, h);
        g.setColor(gamePallete.PANEL_BORDER);
        g.drawRect(0, 0, w - 1, h - 1);
        g.drawString("NPC", w / 2 - 12, h / 2 + 5);
        g.dispose();
        ImageIcon fallback = new ImageIcon(placeholder);
        portraitCache.put(key, fallback);
        return fallback;
    }

    // =========================================================================
    // 6. SLURRED TEXT FORMATTER (BASED ON DROWSINESS & SETTINGS)
    // =========================================================================
    public static String formatAdviceText(String rawText, int drowsiness) {
        if (!slurredTextEnabled || drowsiness < 50) {
            return rawText;
        }
        String slurred = rawText
                .replace("s", "sh")
                .replace("S", "Sh")
                .replace("r", "w");
        if (drowsiness >= 75) {
            slurred += " ...hic!";
        }
        return slurred;
    }
}
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;

/** Debug logging, asset loading, sounds and reusable UI parts. */
public final class Helper {
    private Helper() { }

    public static boolean DEBUG = true;        // console messages
    public static boolean musicOn = true;
    public static boolean sfxOn = true;

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final File ROOT = findRoot();
    private static Clip music;

    // ---------- Debugging ----------
    public static void log(String tag, String message) {
        if (DEBUG) System.out.println("[" + tag + "] " + message);
    }

    public static void error(String tag, String message, Exception e) {
        System.err.println("[ERROR " + tag + "] " + message + (e == null ? "" : " -> " + e));
        if (DEBUG && e != null) e.printStackTrace();
    }

    /** Prints which asset files are found or missing. Called once at startup. */
    public static void checkAssets() {
        log("ASSETS", "Project folder: " + ROOT.getAbsolutePath());
        String[] images = {"backgrounds/menu_bg", "backgrounds/newgame_bg",
            "portraits/player_neutral", "portraits/player_cheerful", "portraits/player_deepthinking",
            "portraits/player_fierce", "portraits/player_tipsy", "portraits/aling_nena",
            "portraits/mang_tomas", "portraits/jessa", "portraits/kuya_ben",
            "portraits/lola_caring", "portraits/tanod_rudy", "portraits/muning"};
        for (String name : images) {
            File f = findImage(name);
            if (f == null) log("ASSETS", "MISSING (using drawn face or scene): " + name);
            else if (loadImage(name) != null) log("ASSETS", "ok: " + f.getName());
        }
        for (String s : new String[]{"click.wav", "footstep-walk.wav", "night_bgm.wav"}) {
            log("ASSETS", (new File(ROOT, "sounds/" + s).isFile() ? "ok: " : "MISSING: ") + s);
        }
    }

    /** Finds the folder that holds backgrounds/, wherever VS Code starts the game from. */
    private static File findRoot() {
        File start = new File("").getAbsoluteFile();
        List<File> tries = new ArrayList<>();
        tries.add(new File(start, "Pour Decisions"));          // opened the parent folder
        for (File d = start; d != null; d = d.getParentFile()) tries.add(d);
        try {                                                  // where the .class files are
            File d = new File(Helper.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (; d != null; d = d.getParentFile()) tries.add(d);
        } catch (Exception e) {
            System.err.println("[ERROR ROOT] " + e);
        }
        for (File d : tries) {
            if (new File(d, "backgrounds").isDirectory()) return d;
        }
        return start;
    }

    public static File file(String relative) { return new File(ROOT, relative); }

    // ---------- Images ----------
    private static File findImage(String nameNoExt) {
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            File f = new File(ROOT, nameNoExt + ext);
            if (f.isFile()) return f;
        }
        return null;
    }

    /** Returns null if the file is missing; callers then draw a fallback. */
    public static BufferedImage loadImage(String nameNoExt) {
        if (CACHE.containsKey(nameNoExt)) return CACHE.get(nameNoExt);
        BufferedImage img = null;
        File f = findImage(nameNoExt);
        if (f != null) {
            try {
                img = ImageIO.read(f);
                if (img == null) {
                    error("IMAGE", f.getName() + " is not a real JPG/PNG (maybe a renamed WEBP). Re-export it.", null);
                }
            } catch (Exception e) {
                error("IMAGE", "Cannot read " + f, e);
            }
        }
        CACHE.put(nameNoExt, img);
        return img;
    }

    /** Draws an image so it fills the area without stretching. */
    public static void drawCover(Graphics g, BufferedImage img, int w, int h) {
        double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int dw = (int) Math.ceil(img.getWidth() * scale);
        int dh = (int) Math.ceil(img.getHeight() * scale);
        g.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
    }

    // ---------- Sounds ----------
    private static Clip openClip(String fileName) {
        File f = file("sounds/" + fileName);
        if (!f.isFile()) return null;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
            AudioFormat src = in.getFormat();
            // convert 24-bit / 32-bit files to the 16-bit PCM that Java plays reliably
            AudioFormat pcm = new AudioFormat(src.getSampleRate(), 16, src.getChannels(), true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.isConversionSupported(pcm, src)
                    ? AudioSystem.getAudioInputStream(pcm, in) : in);
            return clip;
        } catch (Exception e) {
            log("SOUND", "Cannot play " + fileName + ": " + e.getMessage());
            return null;
        }
    }

    public static void playSound(String fileName) {
        if (!sfxOn) return;
        Clip clip = openClip(fileName);
        if (clip == null) return;
        clip.addLineListener(ev -> {
            if (ev.getType() == LineEvent.Type.STOP) clip.close();
        });
        clip.start();
    }

    public static void updateMusic() {
        if (musicOn && music == null) {
            music = openClip("night_bgm.wav");
            if (music != null) music.loop(Clip.LOOP_CONTINUOUSLY);
        } else if (!musicOn && music != null) {
            music.close();
            music = null;
        }
    }

    // ---------- UI parts ----------
    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** A rounded, slightly see-through panel so the town stays visible. */
    public static class Card extends JPanel {
        private final Color fill, border;

        Card(LayoutManager layout, Color fill, Color border) {
            super(layout);
            this.fill = fill;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.dispose();
        }
    }

    public static Card card(LayoutManager layout, int pad) {
        Card c = new Card(layout, alpha(gamePallete.MAROON, 232), alpha(gamePallete.GOLD, 70));
        c.setBorder(BorderFactory.createEmptyBorder(pad, pad, pad, pad));
        return c;
    }

    public static class GameButton extends JButton {
        private final Color base, hover;
        boolean selected;   // stays highlighted (the advice you picked)

        GameButton(String text, Color base, Color hover, Color fg) {
            super(text);
            this.base = base;
            this.hover = hover;
            setForeground(fg);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> playSound("click.wav"));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            boolean lit = selected || (isEnabled() && (getModel().isRollover() || isFocusOwner()));
            g2.setColor(isEnabled() ? (lit ? hover : base) : alpha(base, 215));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(lit ? gamePallete.GOLD : alpha(gamePallete.GOLD, isEnabled() ? 140 : 60));
            g2.setStroke(new BasicStroke(lit ? 2.5f : 1.2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static GameButton maroonButton(String text, int size) {
        GameButton b = new GameButton(text, gamePallete.MAROON, gamePallete.MAROON_HOVER, gamePallete.WHITE);
        b.setFont(gamePallete.bold(size));
        return b;
    }

    /** The main action on a screen: gold with dark text. */
    public static GameButton goldButton(String text, int size) {
        GameButton b = new GameButton(text, gamePallete.GOLD, gamePallete.CREAM_HOVER, gamePallete.TEXT_DARK);
        b.setFont(gamePallete.bold(size));
        return b;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JTextArea textArea(String text, int size) {
        JTextArea t = new JTextArea(text);
        t.setFont(gamePallete.plain(size));
        t.setForeground(gamePallete.WHITE);
        t.setOpaque(false);
        t.setEditable(false);
        t.setFocusable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        return t;
    }

    public static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /** Adds a row to a GridBagLayout column: full width, fixed height, gap below. */
    public static void stack(JPanel column, JComponent child, int height, int gap) {
        child.setPreferredSize(new Dimension(10, height));
        child.setMinimumSize(new Dimension(10, height));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, gap, 0);
        column.add(child, c);
    }
}

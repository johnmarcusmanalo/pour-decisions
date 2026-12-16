import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;

public final class gamePallete {

    // Prevent instantiation of utility/constant class
    private gamePallete() {}

    // Background Colors
    public static final Color BG_PRIMARY      = Color.decode("#642324");
    public static final Color BG_SECONDARY    = Color.decode("#EFC732");
    public static final Color BG_SKY_DAY      = Color.decode("#000000");
    public static final Color BG_SKY_NIGHT    = Color.decode("#000000");

    //  Component & HUD Colors
    public static final Color PANEL_SURFACE   = Color.decode("#642324");
    public static final Color PANEL_BORDER    = Color.decode("#EFC732");
    public static final Color TEXT_TITLES    = Color.decode("#EFC732");
    public static final Color TEXT_BUTTONS    = Color.decode("#FFFFFF");
    public static final Color BUTTON_BORDERS    = Color.decode("#E0BA30");
    public static final Color TEXT_MUTED      = Color.decode("#CCCCCC");
    public static final Color ACCENT_PRIMARY  = Color.decode("#000000");
    public static final Color ACCENT_SUCCESS  = Color.decode("#000000");
    public static final Color ACCENT_WARNING  = Color.decode("#000000");
    public static final Color ACCENT_DANGER   = Color.decode("#000000");

    // Optional Reusable Paints / Helpers 
    public static Paint createVerticalSkyPaint(int height, boolean isNight) {
        Color top = isNight ? BG_SKY_NIGHT : BG_SKY_DAY;
        Color bottom = isNight ? PANEL_SURFACE : Color.decode("#E0F2FE");
        return new GradientPaint(0, 0, top, 0, Math.max(1, height), bottom);
    }

    public static void fillBackground(Graphics2D g2d, int width, int height, Color color) {
        g2d.setColor(color);
        g2d.fillRect(0, 0, width, height);
    }
}
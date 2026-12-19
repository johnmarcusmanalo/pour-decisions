import java.awt.Color;
import java.awt.Font;

/** All colors and fonts of the game. Change the hex codes here only. */
public final class gamePallete {

    // Prevent instantiation of utility/constant class
    private gamePallete() {}

    // Main theme
    public static final Color PANEL_SURFACE  = Color.decode("#642324");
    public static final Color PANEL_BORDER   = Color.decode("#EFC732");
    public static final Color TEXT_TITLES    = Color.decode("#EFC732");
    public static final Color TEXT_BUTTONS   = Color.decode("#FFFFFF");
    public static final Color BUTTON_BORDERS = Color.decode("#E0BA30");
    public static final Color TEXT_MUTED     = Color.decode("#CCCCCC");

    // Names used by the game screens
    public static final Color MAROON        = PANEL_SURFACE;
    public static final Color MAROON_HOVER  = Color.decode("#843234");
    public static final Color MAROON_DARK   = Color.decode("#431719");
    public static final Color GOLD          = PANEL_BORDER;
    public static final Color PINK_BORDER   = Color.decode("#E3A3A8");
    public static final Color WHITE         = TEXT_BUTTONS;
    public static final Color CREAM_BUTTON  = Color.decode("#F8F8F8");
    public static final Color CREAM_HOVER   = Color.decode("#FFEFC0");
    public static final Color TEXT_DARK     = Color.decode("#141414");
    public static final Color DROWSY_FILL   = Color.decode("#8FB8FF");
    public static final Color DROWSY_DANGER = Color.decode("#FF8A65");

    // Backup night scene (only used if a background image is missing)
    public static final Color SKY_TOP    = Color.decode("#0B1A4A");
    public static final Color SKY_BOTTOM = Color.decode("#2453A6");
    public static final Color HILL       = Color.decode("#12244A");
    public static final Color HOUSE      = Color.decode("#1B2038");
    public static final Color WINDOW     = Color.decode("#FFC65C");
    public static final Color ROAD       = Color.decode("#55586B");

    // Fonts
    public static Font bold(int size)  { return new Font("SansSerif", Font.BOLD, size); }
    public static Font plain(int size) { return new Font("SansSerif", Font.PLAIN, size); }
}

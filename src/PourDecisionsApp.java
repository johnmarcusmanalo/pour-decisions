import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.*;

/** Start the game from here. Creates the window and switches between screens. */
public class PourDecisionsApp {
    public static final int WIDTH = 1024, HEIGHT = 800;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final mainMenuPanel menu = new mainMenuPanel(this::newGame, this::continueGame);
    private final gameplayPanel game = new gameplayPanel(this::showMenu, this::newGame);

    private PourDecisionsApp() {
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        root.add(menu, "menu");
        root.add(game, "game");

        JFrame frame = new JFrame("Pour Decisions?");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.setResizable(false);
        frame.pack();                       // game area is exactly 1024 x 800
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void newGame() {
        play(new GameState());
    }

    private void continueGame() {
        play(GameState.load());
    }

    private void play(GameState state) {
        game.start(state);
        cards.show(root, "game");
    }

    private void showMenu() {
        menu.showMenu();
        cards.show(root, "menu");
    }

    public static void main(String[] args) {
        Helper.checkAssets();
        SwingUtilities.invokeLater(() -> {
            new PourDecisionsApp();
            Helper.updateMusic();
        });
    }
}

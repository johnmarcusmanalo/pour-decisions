import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class PourDecisionsApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pour Decisions");  // Main Frame for the Game.
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(Helper.WIN_W, Helper.WIN_H); // Helper Java File, keeping the dimensions consistent across the game.
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);

            CardLayout rootCards = new CardLayout();
            JPanel rootPanel = new JPanel(rootCards);

            final mainMenuPanel[] menuRef = new mainMenuPanel[1];
            final gameplayPanel[] gameRef = new gameplayPanel[1];

            menuRef[0] = new mainMenuPanel(
                    () -> {
                        Helper.activeRunState = new Helper.RunState();
                        gameRef[0].loadFromActiveRun();
                        rootCards.show(rootPanel, "GAMEPLAY");
                    },
                    () -> {
                        gameRef[0].loadFromActiveRun();
                        rootCards.show(rootPanel, "GAMEPLAY");
                    }
            );

            gameRef[0] = new gameplayPanel(() -> {
                menuRef[0].refreshMenuState();
                rootCards.show(rootPanel, "MENU");
            });

            rootPanel.add(menuRef[0], "MENU");
            rootPanel.add(gameRef[0], "GAMEPLAY");

            frame.setContentPane(rootPanel);
            frame.setVisible(true);

            Helper.playBGM("sounds/night_bgm.wav");
        });
    }
}
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JPanel;

/** A panel with a backdrop. Draws a simple night town if the image is missing. */
public class BackgroundPanel extends JPanel {
    private final String imageName;

    public BackgroundPanel(String imageName) {
        super((java.awt.LayoutManager) null);   // each screen sets its own layout
        this.imageName = imageName;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        BufferedImage img = Helper.loadImage("backgrounds/" + imageName);
        if (img != null) {
            Helper.drawCover(g, img, getWidth(), getHeight());
        } else {
            drawNight((Graphics2D) g.create(), getWidth(), getHeight());
        }
    }

    private void drawNight(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, gamePallete.SKY_TOP, 0, h, gamePallete.SKY_BOTTOM));
        g.fillRect(0, 0, w, h);

        Random r = new Random(7);   // fixed seed: the scene never flickers
        g.setColor(gamePallete.WHITE);
        for (int i = 0; i < 130; i++) g.fillRect(r.nextInt(w), r.nextInt(h / 2), 2, 2);
        g.fillOval(w * 68 / 100, 55, 54, 54);
        g.setColor(gamePallete.SKY_TOP);
        g.fillOval(w * 68 / 100 + 15, 49, 52, 52);

        g.setColor(gamePallete.HILL);
        g.fillOval(-200, h / 2, w, h / 2);
        g.fillOval(w / 2, h / 2 + 30, w, h / 2);

        int ground = h * 76 / 100;
        for (int x = 0; x < w; x += 130) {
            int hh = 70 + r.nextInt(70);
            g.setColor(gamePallete.HOUSE);
            g.fillRect(x + 12, ground - hh, 95, hh);
            g.fillPolygon(new int[]{x, x + 60, x + 120},
                    new int[]{ground - hh, ground - hh - 45, ground - hh}, 3);
            g.setColor(gamePallete.WINDOW);
            g.fillRect(x + 30, ground - hh + 20, 16, 20);
            g.fillRect(x + 72, ground - hh + 20, 16, 20);
        }
        g.setColor(gamePallete.HILL);
        g.fillRect(0, ground, w, h - ground);
        g.setColor(gamePallete.ROAD);
        g.fillPolygon(new int[]{w * 45 / 100, w * 55 / 100, w * 80 / 100, w * 20 / 100},
                new int[]{ground, ground, h, h}, 4);
        g.dispose();
    }
}

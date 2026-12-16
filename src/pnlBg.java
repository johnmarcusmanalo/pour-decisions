import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class pnlBg extends JPanel {

    private BufferedImage backgroundImage;
    private final int targetWidth;
    private final int targetHeight;

    // Uses the image's natural dimensions (with fallback dimensions if missing)
    public pnlBg (String resourceOrFilePath, int fallbackWidth, int fallbackHeight) {
        setOpaque(true);
        loadImage(resourceOrFilePath);

        if (backgroundImage != null) {
            this.targetWidth = backgroundImage.getWidth();
            this.targetHeight = backgroundImage.getHeight();
        } else {
            this.targetWidth = fallbackWidth;
            this.targetHeight = fallbackHeight;
        }

        Dimension fixedSize = new Dimension(targetWidth, targetHeight);
        setPreferredSize(fixedSize);
        setMinimumSize(fixedSize);
        setMaximumSize(fixedSize);
    }

    private void loadImage(String path) {
        try {
            URL resourceUrl = getClass().getResource(path);
            if (resourceUrl != null) {
                backgroundImage = ImageIO.read(resourceUrl);
                return;
            }

            File file = new File(path);
            if (file.exists()) {
                backgroundImage = ImageIO.read(file);
            } else {
                System.err.println("Background image not found: " + path);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setBackgroundImage(BufferedImage image) {
        this.backgroundImage = image;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        } finally {
            g2d.dispose();
        }
    }
}
package osrxnotes;

import javax.swing.*;
import java.awt.*;

public class JImij extends JLabel {
    private Image originalImage;
    private boolean smoothScaling = true; // default: true (blurry/smooth)

    public JImij() {
        super();
    }

    public JImij(ImageIcon icon) {
        super();
        setImage(icon);
    }

    public JImij(Image image) {
        super();
        setImage(image);
    }

    public JImij(ImageIcon icon, boolean smoothScaling) {
        super();
        this.smoothScaling = smoothScaling;
        setImage(icon);
    }

    public JImij(Image image, boolean smoothScaling) {
        super();
        this.smoothScaling = smoothScaling;
        setImage(image);
    }

    /**
     * Sets or updates the image displayed by this label.
     */
    public void setImage(ImageIcon icon) {
        this.originalImage = (icon != null) ? icon.getImage() : null;
        repaint();
    }

    /**
     * Sets or updates the image displayed by this label.
     */
    public void setImage(Image image) {
        this.originalImage = image;
        repaint();
    }

    /**
     * Sets whether the image should be scaled smoothly (bilinear, default) 
     * or pixel-perfect/sharp (nearest-neighbor).
     */
    public void setSmoothScaling(boolean smoothScaling) {
        this.smoothScaling = smoothScaling;
        repaint();
    }

    public boolean isSmoothScaling() {
        return smoothScaling;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (originalImage == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();

        // Dynamically switch rendering hints based on smoothScaling preference
        if (smoothScaling) {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        } else {
            // Pixel-perfect / nearest-neighbor mode for crisp low-res pixel art
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }

        int labelWidth = getWidth();
        int labelHeight = getHeight();

        int imgWidth = originalImage.getWidth(this);
        int imgHeight = originalImage.getHeight(this);

        if (imgWidth <= 0 || imgHeight <= 0) {
            g2d.dispose();
            return;
        }

        // Calculate scale factors for width and height
        double scaleX = (double) labelWidth / imgWidth;
        double scaleY = (double) labelHeight / imgHeight;

        // Use Math.min to fit the image entirely inside the label (letterboxing)
        // Switch to Math.max if you prefer filling the label completely (cropping)
        double scale = Math.min(scaleX, scaleY);

        int scaledWidth = (int) (imgWidth * scale);
        int scaledHeight = (int) (imgHeight * scale);

        // Center the image within the label area
        int x = (labelWidth - scaledWidth) / 2;
        int y = (labelHeight - scaledHeight) / 2;

        // Draw the scaled image
        g2d.drawImage(originalImage, x, y, scaledWidth, scaledHeight, this);
        g2d.dispose();
    }
}
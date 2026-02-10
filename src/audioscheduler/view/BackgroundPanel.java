package audioscheduler.view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class BackgroundPanel extends JPanel {
    private BufferedImage backgroundImage;
    
    public BackgroundPanel() {
        try {
            backgroundImage = ImageIO.read(getClass().getResource("/audioscheduler/Background.jpg"));
        } catch (Exception e) {
            System.err.println("Could not load background image: " + e.getMessage());
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            Graphics2D g2d = (Graphics2D) g.create();            
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.60f));
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);            
            g2d.dispose();
        } else {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}

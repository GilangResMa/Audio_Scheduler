package audioscheduler.view;

import javax.swing.*;
import java.awt.*;

public class TransparentPanel extends JPanel {
    private float opacity;
    
    public TransparentPanel(float opacity) {
        this.opacity = opacity;
        setOpaque(false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, getWidth(), getHeight());        
        g2d.dispose();
    }
}

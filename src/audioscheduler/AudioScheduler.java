package audioscheduler;

import audioscheduler.controller.AudioController;
import audioscheduler.view.MainView;
import javax.swing.*;

public class AudioScheduler {
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            MainView view = new MainView();
            AudioController controller = new AudioController(view);
            
            view.setVisible(true);
        });
    }
}

package com.game.logistics;

import com.game.logistics.controller.GameController;
import com.game.logistics.gui.NewMainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController();
            NewMainFrame mainFrame = new NewMainFrame(controller);
            mainFrame.setVisible(true);
        });
    }
}

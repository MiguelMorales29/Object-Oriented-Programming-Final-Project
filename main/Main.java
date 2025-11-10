package main;

import gui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
    
    private static void createAndShowGUI() {
        System.out.println("Starting JMCM School Supplies Inventory System...");
        
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
    }
}
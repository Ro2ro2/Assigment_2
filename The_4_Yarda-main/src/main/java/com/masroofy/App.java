package com.masroofy;

import com.masroofy.view.MainFrame;
import javax.swing.*;

public class App {

    public static void main(String[] args) {
       SwingUtilities.invokeLater(() -> {
           MainFrame frame = new MainFrame();
           frame.setVisible(true);
       });
    }
}
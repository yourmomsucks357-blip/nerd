package com.example.burp;

import javax.swing.*;
import java.awt.*;

public class ResultDialog extends JDialog {
    public ResultDialog(Frame owner, String title, String content) {
        super(owner, title, true);
        JTextArea textArea = new JTextArea(20, 80);
        textArea.setText(content);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        getContentPane().add(scrollPane);
        pack();
        setLocationRelativeTo(owner);
    }
}

package com.example.burp;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ChatWindow extends JFrame {
    private final JTextArea chatArea;
    private final JTextField inputField;
    private final JButton sendButton;
    private final JComboBox<String> modelComboBox;
    private final OpenRouterApiClient apiClient;
    private final MontoyaApi api;
    private final List<String> conversationHistory = new ArrayList<>();

    public ChatWindow(MontoyaApi api, OpenRouterApiClient apiClient) {
        this.api = api;
        this.apiClient = apiClient;
        setTitle("Burp OpenRouter Chat");
        setSize(600, 400);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("Send");
        modelComboBox = new JComboBox<>();

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        JPanel modelPanel = new JPanel(new FlowLayout());
        modelPanel.add(new JLabel("Model:"));
        modelPanel.add(modelComboBox);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(modelPanel, BorderLayout.NORTH);
        southPanel.add(bottomPanel, BorderLayout.CENTER);

        add(southPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        updateModels();
    }

    public void setSelectedRequestResponse(HttpRequestResponse requestResponse) {
        String request = requestResponse.request().toString();
        String response = requestResponse.response() != null ? requestResponse.response().toString() : "";
        String requestInfo = "\n\n--- Selected Request ---\n" + request + "\n--- End Selected Request ---\n\n" +
                             "\n\n--- Selected Response ---\n" + response + "\n--- End Selected Response ---\n\n";
        inputField.setText(inputField.getText() + requestInfo);
    }

    private void sendMessage() {
        String message = inputField.getText();
        if (message.isEmpty()) {
            return;
        }

        conversationHistory.add("User: " + message);
        updateChatArea();
        inputField.setText("");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String selectedModel = (String) modelComboBox.getSelectedItem();
                return apiClient.sendChatCompletion(selectedModel, String.join("\n", conversationHistory));
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    conversationHistory.add("AI: " + response);
                    updateChatArea();
                } catch (Exception e) {
                    conversationHistory.add("AI: Error - " + e.getMessage());
                    updateChatArea();
                }
            }
        }.execute();
    }

    private void updateChatArea() {
        chatArea.setText(String.join("\n", conversationHistory));
    }

    private void updateModels() {
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return apiClient.getFreeModels();
            }

            @Override
            protected void done() {
                try {
                    List<String> models = get();
                    modelComboBox.removeAllItems();
                    models.forEach(modelComboBox::addItem);
                } catch (Exception e) {
                    // Handle exception
                }
            }
        }.execute();
    }
}

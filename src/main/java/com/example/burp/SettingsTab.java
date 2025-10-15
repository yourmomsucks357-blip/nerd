package com.example.burp;

import burp.api.montoya.MontoyaApi;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

public class SettingsTab {
    private final MontoyaApi api;
    private final JTextField apiKeyField;
    private final JComboBox<String> modelComboBox;
    private final JTextArea promptTextArea;
    private final OpenRouterApiClient apiClient;
    private ChatWindow chatWindow;

    private static final String API_KEY_SETTING = "openrouter.apiKey";
    private static final String MODEL_SETTING = "openrouter.model";
    private static final String PROMPT_SETTING = "openrouter.prompt";


    public SettingsTab(MontoyaApi api, OpenRouterApiClient apiClient) {
        this.api = api;
        this.apiClient = apiClient;
        this.apiKeyField = new JTextField(30);
        this.modelComboBox = new JComboBox<>();
        this.promptTextArea = new JTextArea(10, 50);

        loadSettings();
        apiClient.setApiKey(getApiKey());


        apiKeyField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                api.persistence().preferences().setString(API_KEY_SETTING, apiKeyField.getText());
                apiClient.setApiKey(getApiKey());
            }
        });

        modelComboBox.addActionListener(e -> {
            if (modelComboBox.getSelectedItem() != null) {
                api.persistence().preferences().setString(MODEL_SETTING, (String) modelComboBox.getSelectedItem());
            }
        });

        promptTextArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                api.persistence().preferences().setString(PROMPT_SETTING, promptTextArea.getText());
            }
        });
    }

    private void loadSettings() {
        apiKeyField.setText(api.persistence().preferences().getString(API_KEY_SETTING));
        promptTextArea.setText(api.persistence().preferences().getString(PROMPT_SETTING));
    }

    public String getTabCaption() {
        return "OpenRouter Settings";
    }

    public Component getUiComponent() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("API Key:"), gbc);

        gbc.gridx = 1;
        panel.add(apiKeyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Model:"), gbc);

        gbc.gridx = 1;
        panel.add(modelComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Prompt:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(promptTextArea), gbc);

        JButton updateButton = new JButton("Update Models");
        updateButton.addActionListener(e -> updateModels());
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(updateButton, gbc);

        JButton openChatButton = new JButton("Open Chat");
        openChatButton.addActionListener(e -> openChatWindow());
        gbc.gridx = 2;
        gbc.gridy = 3;
        panel.add(openChatButton, gbc);

        updateModels();

        return panel;
    }

    private void openChatWindow() {
        if (chatWindow == null) {
            chatWindow = new ChatWindow(api, apiClient);
        }
        chatWindow.setVisible(true);
    }

    public ChatWindow getChatWindow() {
        openChatWindow();
        return chatWindow;
    }

    public String getApiKey() {
        return apiKeyField.getText();
    }

    public String getSelectedModel() {
        return (String) modelComboBox.getSelectedItem();
    }

    public String getPrompt() {
        return promptTextArea.getText();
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
                    String savedModel = api.persistence().preferences().getString(MODEL_SETTING);
                    if (savedModel != null) {
                        modelComboBox.setSelectedItem(savedModel);
                    }
                } catch (Exception e) {
                    api.logging().logToError("Error fetching models: " + e.getMessage());
                }
            }
        }.execute();
    }
}

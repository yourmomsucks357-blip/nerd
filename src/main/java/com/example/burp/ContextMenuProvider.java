package com.example.burp;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ContextMenuProvider implements ContextMenuItemsProvider {
    private final MontoyaApi api;
    private final SettingsTab settingsTab;
    private final OpenRouterApiClient apiClient;

    public ContextMenuProvider(MontoyaApi api, SettingsTab settingsTab, OpenRouterApiClient apiClient) {
        this.api = api;
        this.settingsTab = settingsTab;
        this.apiClient = apiClient;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        JMenuItem analyzeMenuItem = new JMenuItem("Send to OpenRouter for Analysis");
        analyzeMenuItem.addActionListener(e -> {
            for (HttpRequestResponse requestResponse : event.selectedRequestResponses()) {
                analyzeRequest(requestResponse);
            }
        });
        menuItems.add(analyzeMenuItem);

        JMenuItem sendToChatItem = new JMenuItem("Send to Chat");
        sendToChatItem.addActionListener(e -> {
            ChatWindow chatWindow = settingsTab.getChatWindow();
            if (chatWindow != null) {
                for (HttpRequestResponse requestResponse : event.selectedRequestResponses()) {
                    chatWindow.setSelectedRequestResponse(requestResponse);
                }
                chatWindow.setVisible(true);
            }
        });
        menuItems.add(sendToChatItem);

        return menuItems;
    }

    private void analyzeRequest(HttpRequestResponse requestResponse) {
        String prompt = settingsTab.getPrompt();
        String request = requestResponse.request().toString();
        String response = requestResponse.response() != null ? requestResponse.response().toString() : "";

        String fullPrompt = prompt
                .replace("{REQUEST}", request)
                .replace("{RESPONSE}", response);

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return apiClient.sendChatCompletion(settingsTab.getSelectedModel(), fullPrompt);
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    Frame suiteFrame = api.userInterface().swingUtils().suiteFrame();
                    ResultDialog resultDialog = new ResultDialog(suiteFrame, "OpenRouter Analysis", result);
                    resultDialog.setVisible(true);
                } catch (Exception e) {
                    api.logging().logToError("Error during analysis: " + e.getMessage());
                }
            }
        }.execute();
    }
}

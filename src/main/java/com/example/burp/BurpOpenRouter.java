package com.example.burp;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

public class BurpOpenRouter implements BurpExtension {
    private MontoyaApi api;
    private SettingsTab settingsTab;
    private OpenRouterApiClient apiClient;

    @Override
    public void initialize(MontoyaApi api) {
        this.api = api;
        api.extension().setName("Burp OpenRouter");

        apiClient = new OpenRouterApiClient(null); // API key will be set from the settings tab
        settingsTab = new SettingsTab(api, apiClient);
        api.userInterface().registerSuiteTab(settingsTab.getTabCaption(), settingsTab.getUiComponent());

        api.userInterface().registerContextMenuItemsProvider(new ContextMenuProvider(api, settingsTab, apiClient));
    }
}

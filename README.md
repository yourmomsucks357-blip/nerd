# Burp OpenRouter Extension

This Burp Suite extension provides interactive, AI-powered analysis of HTTP requests using the OpenRouter API. It allows you to send requests to a variety of free AI models for analysis and guidance, and includes a chat feature for interactive assistance.

## Features

- **Interactive Analysis:** Send any HTTP request to an AI model for analysis directly from the right-click context menu.
- **Chat Window:** A dedicated chat window for interactive analysis and guidance.
- **Dynamic Model Selection:** The extension dynamically fetches the list of free models from the OpenRouter API.
- **Custom Prompts:** Customize the prompt used for analysis to tailor the AI's response to your needs.
- **Persistent Settings:** Your API key and selected model are saved between Burp Suite restarts.
- **Context-Aware Chat:** The chat window can be populated with the currently selected request/response for easy analysis.

## Installation

1.  **Build the extension:**
    ```bash
    ./gradlew build
    ```
    The built JAR file will be located at `build/libs/BurpOpenRouter.jar`.

2.  **Load the extension in Burp Suite:**
    - Go to the "Extensions" tab in Burp Suite.
    - Click "Add" and select the `BurpOpenRouter.jar` file.

## Usage

1.  **Configure the extension:**
    - Go to the "OpenRouter Settings" tab.
    - Enter your OpenRouter API key.
    - Click "Update Models" to fetch the list of free models.
    - Select a model from the dropdown.
    - Customize the prompt to your liking. The placeholders `{REQUEST}` and `{RESPONSE}` will be replaced with the actual request and response data.

2.  **Interactive Analysis:**
    - Right-click on any request in Burp Suite.
    - Select "Send to OpenRouter".
    - The analysis results will be displayed in a dialog.

3.  **Chat Window:**
    - Click "Open Chat" in the "OpenRouter Settings" tab to open the chat window.
    - Select a model and ask questions.
    - Use the "Use Selected Request" button to load the currently selected request/response into the chat.

---

Developed by VenTheZone

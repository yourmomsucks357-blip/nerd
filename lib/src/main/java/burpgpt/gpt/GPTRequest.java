package burpgpt.gpt;

import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import lombok.Getter;

public class GPTRequest {
    @Getter
    private final int n;
    @Getter
    private String model;
    @Getter
    private final int maxPromptSize;
    @Getter
    private String prompt;
    private final String url;
    private final String method;
    private final String requestHeaders;
    private final String requestBody;
    private final String responseHeaders;
    private final String responseBody;

    private final String request;
    private final String response;

    public GPTRequest(HttpRequest httpRequest, HttpResponse httpResponse, String model, int n, int maxPromptSize) {
        this.url = httpRequest.url() != null ? httpRequest.url() : "";
        this.method = httpRequest.method() != null ? httpRequest.method() : "";
        this.requestHeaders = httpRequest.headers() != null ? httpRequest.headers().toString() : "";
        this.requestBody = httpRequest.bodyToString() != null ? httpRequest.bodyToString() : "";
        this.responseHeaders = httpResponse != null && httpResponse.headers() != null ? httpResponse.headers().toString() : "";
        this.responseBody = httpResponse != null && httpResponse.bodyToString() != null ? httpResponse.bodyToString() : "";

        this.request = httpRequest.toString() != null ? httpRequest.toString() : "";
        this.response = httpResponse != null && httpResponse.toString() != null ? httpResponse.toString() : "";

        this.model = model;
        this.n = n;
        this.maxPromptSize = maxPromptSize;
    }

    public void setPrompt(String prompt) {
        if (prompt == null) {
            this.prompt = "";
            return;
        }

        String[] placeholders = {
                "{URL}", "{METHOD}", "{REQUEST_HEADERS}",
                "{REQUEST_BODY}", "{RESPONSE_HEADERS}", "{RESPONSE_BODY}",
                "{REQUEST}", "{RESPONSE}" };
        String[] replacements = {
                url, method, requestHeaders,
                requestBody, responseHeaders, responseBody,
                request, response };

        for (int i = 0; i < placeholders.length; i++) {
            prompt = prompt.replace(placeholders[i], replacements[i]);
        }

        boolean isTruncated = prompt.length() > maxPromptSize;
        prompt = prompt.replace("{IS_TRUNCATED_PROMPT}", Boolean.toString(isTruncated));

        if (isTruncated) {
            prompt = prompt.substring(0, maxPromptSize);
        }

        this.prompt = prompt;
    }
}

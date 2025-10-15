package burpgpt.http;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.tuple.Pair;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import burp.MyBurpExtension;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.logging.Logging;
import burpgpt.gpt.GPTRequest;
import burpgpt.gpt.GPTResponse;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;

public class GPTClient {

  private static final int CONNECTION_TIMEOUT_SECONDS = 60;
  private static final int READ_TIMEOUT_SECONDS = 60;
  private static final int WRITE_TIMEOUT_SECONDS = 60;

  private volatile String apiKey;
  private volatile String model;
  private volatile int maxPromptSize;
  private volatile String prompt;
  private final OkHttpClient client;
  private final Gson gson;
  private Logging logging;

  public GPTClient(String apiKey, String model, String prompt, int maxPromptSize, Logging logging) {
    this.apiKey = apiKey;
    this.model = model;
    this.prompt = prompt;
    this.maxPromptSize = maxPromptSize;
    this.logging = logging;
    client = new OkHttpClient.Builder()
        .connectTimeout(CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build();
    gson = new Gson();
  }

  public synchronized void updateSettings(String newApiKey, String newModelId, int newMaxPromptSize, String newPrompt) {
    this.apiKey = newApiKey;
    this.model = newModelId;
    this.maxPromptSize = newMaxPromptSize;
    this.prompt = newPrompt;
  }

  public void shutdown() {
    if (client != null) {
      client.dispatcher().executorService().shutdown();
      client.connectionPool().evictAll();
    }
  }

  public Pair<GPTRequest, GPTResponse> identifyVulnerabilities(HttpRequestResponse selectedMessage) throws IOException {
    HttpRequest selectedRequest = selectedMessage.request();
    HttpResponse selectedResponse = selectedMessage.response();

    if (MyBurpExtension.DEBUG) {
      logging.logToOutput("[*] Selected request:");
      logging.logToOutput(String.format("- url: %s\n" +
          "- method: %s\n" +
          "- headers: %s\n" +
          "- body: %s",
          selectedRequest.url(),
          selectedRequest.method(),
          selectedRequest.headers().toString(),
          selectedRequest.bodyToString()));

      logging.logToOutput("[*] Selected response:");
      logging.logToOutput(String.format("- headers: %s\n" +
          "- body: %s",
          selectedResponse.headers().toString(),
          selectedResponse.bodyToString()));
    }

    GPTRequest gptRequest = new GPTRequest(selectedRequest, selectedResponse, model, 1, maxPromptSize);
    GPTResponse gptResponse = getCompletions(gptRequest, apiKey, model, prompt);
    return Pair.of(gptRequest, gptResponse);
  }

  private GPTResponse getCompletions(GPTRequest gptRequest, String apiKey, String model, String prompt)
      throws IOException {
    gptRequest.setPrompt(prompt);

    String apiEndpoint = "https://openrouter.ai/api/v1/chat/completions";
    MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("model", model);

    JsonArray messages = new JsonArray();
    JsonObject userMessage = new JsonObject();
    userMessage.addProperty("role", "user");
    userMessage.addProperty("content", gptRequest.getPrompt());
    messages.add(userMessage);
    jsonObject.add("messages", messages);

    jsonObject.addProperty("max_tokens", gptRequest.getMaxPromptSize());
    jsonObject.addProperty("n", gptRequest.getN());
    String jsonBody = gson.toJson(jsonObject);

    RequestBody body = RequestBody.create(jsonBody, JSON);
    Request.Builder requestBuilder = new Request.Builder()
        .url(apiEndpoint)
        .addHeader("Content-Type", "application/json");

    // Only add Authorization header if API key is not "free"
    if (!"free".equals(apiKey)) {
        requestBuilder.addHeader("Authorization", "Bearer " + apiKey);
    }

    Request request = requestBuilder
        .post(body)
        .build();

    if (MyBurpExtension.DEBUG) {
      // Write the request body to a buffer
      Buffer buffer = new Buffer();
      request.body().writeTo(buffer);

      logging.logToOutput("[+] Completion request sent:");
      logging.logToOutput(String.format("- request: %s\n" +
          "- requestBody: %s", request, buffer.readUtf8()));
    }

    try (Response response = client.newCall(request).execute()) {
      if (!response.isSuccessful()) {
        handleErrorResponse(response);
      } else {
        String responseBody = response.body().string();

        if (MyBurpExtension.DEBUG) {
          logging.logToOutput("[+] Completion response received:");
          logging.logToOutput(String.format("- responseBody: %s",
              responseBody));
        }

        return gson.fromJson(responseBody, GPTResponse.class);
      }
    } catch (IOException e) {
      throw new IOException("Failed to get completions from OpenRouter API", e);
    }
    throw new IOException("Unexpected error: no response from OpenRouter API");
  }

  private void handleErrorResponse(Response response) throws IOException {
    int statusCode = response.code();
    String responseBody = response.body().string();

    try {
      JsonObject errorJson = gson.fromJson(responseBody, JsonObject.class);
      String errorMessage = responseBody;

      if (errorJson != null && errorJson.has("error")) {
        JsonObject errorObj = errorJson.getAsJsonObject("error");
        if (errorObj.has("message")) {
          errorMessage = errorObj.get("message").getAsString();
        }
      }

      switch (statusCode) {
        case 400:
          throw new IOException(String.format("Bad request (400): %s", errorMessage));
        case 401:
          throw new IOException(String.format("Unauthorized (401): %s. Please check your API key.", errorMessage));
        case 429:
          throw new IOException(String.format("Rate limit exceeded (429): %s", errorMessage));
        default:
          throw new IOException(String.format("OpenRouter API error (%d): %s", statusCode, errorMessage));
      }
    } catch (Exception e) {
      throw new IOException(String.format("HTTP error (%d): %s", statusCode, responseBody));
    }
  }
}

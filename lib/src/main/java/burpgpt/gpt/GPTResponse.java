package burpgpt.gpt;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

import lombok.Getter;

@Getter
public class GPTResponse {
    private List<Choice> choices;
    private String model;
    private String id;
    @SerializedName("created")
    private long createdTimestamp;
    @SerializedName("usage")
    private Usage usage;

    public GPTResponse(List<Choice> choices) {
        this.choices = choices;
    }

    @Getter
    public static class Message {
        private String role;
        private String content;
    }

    @Getter
    public class Choice {
        private int index;
        private Message message;
        @SerializedName("finish_reason")
        private String finishReason;

        public String getText() {
            return message != null ? message.getContent() : null;
        }

        @Override
        public String toString() {
            return "Choice{" +
                    "index=" + index +
                    ", message=" + message +
                    ", finishReason='" + finishReason + '\'' +
                    '}';
        }
    }

    public List<String> getChoiceTexts() {
        List<String> choiceTexts = new ArrayList<>();
        for (Choice choice : choices) {
            choiceTexts.add(choice.getText());
        }
        return choiceTexts;
    }

    @Getter
    public static class Usage {
        private long promptTokens;
        private long completionTokens;
        private long totalTokens;

        @Override
        public String toString() {
            return "Usage{" +
                    "promptTokens=" + promptTokens +
                    ", completionTokens=" + completionTokens +
                    ", totalTokens=" + totalTokens +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "GPTResponse{" +
                "choices=" + choices +
                ", model='" + model + '\'' +
                ", id='" + id + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                ", usage=" + usage +
                '}';
    }
}

package com.recon365.ai.dto;

import java.util.Map;

public class ChatResponse {
    private String answer;
    private String intent;
    private Map<String, Object> rawData;

    public ChatResponse() {
    }

    public ChatResponse(String answer, String intent, Map<String, Object> rawData) {
        this.answer = answer;
        this.intent = intent;
        this.rawData = rawData;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public Map<String, Object> getRawData() {
        return rawData;
    }

    public void setRawData(Map<String, Object> rawData) {
        this.rawData = rawData;
    }
}

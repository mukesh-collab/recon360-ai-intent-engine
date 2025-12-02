package com.recon365.ai.dto;

import java.util.Map;

public class IntentResolutionResult {

    private String intent;
    private Map<String, String> params;

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public void setParams(Map<String, String> params) {
        this.params = params;
    }
}

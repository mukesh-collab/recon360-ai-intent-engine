package com.recon365.ai.intent;

import java.util.List;

public class IntentDefinition {

    private final IntentType type;
    private final String description;
    private final List<String> sampleQuestions;
    private final String sqlTemplate;
    private final List<String> requiredParams;

    public IntentDefinition(IntentType type,
                            String description,
                            List<String> sampleQuestions,
                            String sqlTemplate,
                            List<String> requiredParams) {
        this.type = type;
        this.description = description;
        this.sampleQuestions = sampleQuestions;
        this.sqlTemplate = sqlTemplate;
        this.requiredParams = requiredParams;
    }

    public IntentType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getSampleQuestions() {
        return sampleQuestions;
    }

    public String getSqlTemplate() {
        return sqlTemplate;
    }

    public List<String> getRequiredParams() {
        return requiredParams;
    }

    public String getName() {
        return type.name();
    }
}

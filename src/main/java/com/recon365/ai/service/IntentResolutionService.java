package com.recon365.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recon365.ai.dto.IntentResolutionResult;
import com.recon365.ai.intent.IntentCatalog;
import com.recon365.ai.intent.IntentDefinition;
import com.recon365.ai.intent.IntentType;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IntentResolutionService {

    private final ChatClient chatClient;
    private final IntentCatalog intentCatalog;
    private final ObjectMapper objectMapper;

    // 🔧 NOTE: inject ChatClient.Builder, then build()
    public IntentResolutionService(ChatClient.Builder chatClientBuilder,
                                   IntentCatalog intentCatalog,
                                   ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.intentCatalog = intentCatalog;
        this.objectMapper = objectMapper;
    }

    public IntentResolutionResult resolveIntent(String userQuestion) {
        String intentsDescription = intentCatalog.allIntents().stream()
                .map(this::formatIntentForPrompt)
                .collect(Collectors.joining("\n\n"));

        String systemPrompt = ("""
                You are a strict backend router for Recon365 chatbot.
                Your job is to map user questions to ONE of the predefined INTENTS below
                and extract parameters.

                INTENTS:
                %s

                VERY IMPORTANT RULES:
                - If the question is not about extraction, reconciliation, or disputes,
                  or you are NOT SURE which intent matches best,
                  then you MUST use intent "UNKNOWN".
                - If required parameters are missing and you cannot infer them confidently,
                  also use intent "UNKNOWN".

                OUTPUT STRICTLY in JSON with this structure:
                {
                  "intent": "<INTENT_NAME>",
                  "params": {
                    "<paramName>": "<value>"
                  }
                }

                Do NOT output anything else (no explanations, no comments).
                """
        ).formatted(intentsDescription);

        PromptTemplate template = new PromptTemplate("""
                System:
                {systemPrompt}

                User question:
                {question}
                """);

        Prompt prompt = template.create(Map.of(
                "systemPrompt", systemPrompt,
                "question", userQuestion
        ));

        String rawJson = chatClient
                .prompt(prompt)
                .call()
                .content();

        try {
            IntentResolutionResult result =
                    objectMapper.readValue(rawJson, IntentResolutionResult.class);

            if (result.getIntent() == null) {
                result.setIntent(IntentType.UNKNOWN.name());
            } else {
                try {
                    IntentType.valueOf(result.getIntent());
                } catch (IllegalArgumentException ex) {
                    result.setIntent(IntentType.UNKNOWN.name());
                }
            }

            if (result.getParams() == null) {
                result.setParams(Map.of());
            }

            return result;

        } catch (Exception e) {
            IntentResolutionResult fallback = new IntentResolutionResult();
            fallback.setIntent(IntentType.UNKNOWN.name());
            fallback.setParams(Map.of());
            return fallback;
        }
    }

    private String formatIntentForPrompt(IntentDefinition def) {
        String examples = String.join("; ", def.getSampleQuestions());
        String params = def.getRequiredParams().isEmpty()
                ? "None"
                : String.join(", ", def.getRequiredParams());

        return """
                INTENT: %s
                Description: %s
                Required params: %s
                Sample questions: %s
                """.formatted(def.getName(), def.getDescription(), params, examples);
    }
}

package com.recon365.ai.service;

import com.recon365.ai.dto.ChatResponse;
import com.recon365.ai.dto.IntentResolutionResult;
import com.recon365.ai.intent.IntentType;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final IntentResolutionService intentResolutionService;
    private final SqlExecutionService sqlExecutionService;
    private final ChatClient chatClient;
    private final ChatLogService chatLogService;

    // 🔧 NOTE: inject ChatClient.Builder, then build()
    public ChatService(IntentResolutionService intentResolutionService,
                       SqlExecutionService sqlExecutionService,
                       ChatClient.Builder chatClientBuilder,
                       ChatLogService chatLogService) {
        this.intentResolutionService = intentResolutionService;
        this.sqlExecutionService = sqlExecutionService;
        this.chatClient = chatClientBuilder.build();
        this.chatLogService = chatLogService;
    }

    public ChatResponse handleQuestion(String question, String userId) {
        IntentResolutionResult resolution =
                intentResolutionService.resolveIntent(question);

        IntentType intentType = IntentType.valueOf(resolution.getIntent());
        Map<String, String> params = resolution.getParams();

        boolean success = false;
        String errorMessage = null;

        try {
            if (intentType == IntentType.UNKNOWN) {
                String msg = "I couldn't map your question to any known operation. " +
                        "Please rephrase it or restrict it to extraction, reconciliation, or disputes.";

                ChatResponse response = new ChatResponse();
                response.setAnswer(msg);
                response.setIntent(IntentType.UNKNOWN.name());
                response.setRawData(Map.of());

                chatLogService.logInteraction(userId, question, intentType.name(), false,
                        "UNKNOWN intent, no DB call");

                return response;
            }

            List<Map<String, Object>> rows =
                    sqlExecutionService.execute(intentType, params);

            String sqlResultJson = rows.toString();

            PromptTemplate template = new PromptTemplate("""
                    You are a FinTech operations assistant for Recon365.
                    The user asked: {question}
                    
                    You have the database result below:
                    {dbResult}
                    
                    Explain the answer to the user in a concise way.
                    """);

            Prompt prompt = template.create(Map.of(
                    "question", question,
                    "dbResult", sqlResultJson
            ));

            String answerText = chatClient
                    .prompt(prompt)   // ChatClient 1.0 style
                    .call()
                    .content();

            success = true;

            ChatResponse response = new ChatResponse(
                    answerText,
                    intentType.name(),
                    Map.of("rows", rows)
            );

            chatLogService.logInteraction(userId, question, intentType.name(), true, null);

            return response;

        } catch (Exception ex) {
            errorMessage = ex.getMessage();
            chatLogService.logInteraction(userId, question, intentType.name(), false, errorMessage);

            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setIntent(intentType.name());
            errorResponse.setAnswer("I ran into a problem while processing your request. " +
                    "Please try again or contact support.");
            errorResponse.setRawData(Map.of("error", errorMessage));
            return errorResponse;
        }
    }
}

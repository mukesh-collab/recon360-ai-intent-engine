package com.recon365.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatLogService {

    private static final Logger log = LoggerFactory.getLogger(ChatLogService.class);

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ChatLogService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void logInteraction(String userId,
                               String question,
                               String intent,
                               boolean success,
                               String errorMessage) {
        log.info("Chat interaction | userId={} | intent={} | success={} | error={}",
                userId, intent, success, errorMessage);

        try {
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("userId", userId)
                    .addValue("question", question)
                    .addValue("intent", intent)
                    .addValue("success", success)
                    .addValue("errorMessage", errorMessage);

            jdbcTemplate.update("""
                    INSERT INTO chat_audit_log (user_id, question, intent, success, error_message)
                    VALUES (:userId, :question, :intent, :success, :errorMessage)
                    """, params);
        } catch (Exception ex) {
            log.warn("Failed to persist chat audit log", ex);
        }
    }
}

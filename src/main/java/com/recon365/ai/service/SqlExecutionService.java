package com.recon365.ai.service;

import com.recon365.ai.intent.IntentCatalog;
import com.recon365.ai.intent.IntentDefinition;
import com.recon365.ai.intent.IntentType;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SqlExecutionService {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final IntentCatalog intentCatalog;

    public SqlExecutionService(NamedParameterJdbcTemplate jdbcTemplate,
                               IntentCatalog intentCatalog) {
        this.jdbcTemplate = jdbcTemplate;
        this.intentCatalog = intentCatalog;
    }

    public List<Map<String, Object>> execute(IntentType intentType, Map<String, String> params) {

        IntentDefinition def = intentCatalog.findByType(intentType)
                .orElseThrow(() -> new IllegalArgumentException("Unknown intent: " + intentType));

        if (def.getSqlTemplate() == null) {
            throw new IllegalStateException("Intent " + intentType + " has no SQL template");
        }

        for (String p : def.getRequiredParams()) {
            if (!params.containsKey(p)) {
                throw new IllegalArgumentException("Missing required param '" + p + "' for intent " + intentType);
            }
        }

        MapSqlParameterSource sqlParams = new MapSqlParameterSource();
        params.forEach(sqlParams::addValue);

        try {
            return jdbcTemplate.queryForList(def.getSqlTemplate(), sqlParams);
        } catch (DataAccessException ex) {
            throw new RuntimeException("DB error while executing intent " + intentType, ex);
        }
    }
}

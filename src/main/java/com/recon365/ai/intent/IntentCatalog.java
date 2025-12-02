package com.recon365.ai.intent;

import com.recon365.ai.entity.IntentEntity;
import com.recon365.ai.repository.IntentRepository;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class IntentCatalog {

    private final IntentRepository intentRepo;
    private Map<String, IntentDefinition> cache = new HashMap<>();

    public IntentCatalog(IntentRepository intentRepo) {
        this.intentRepo = intentRepo;
    }

    @PostConstruct
    public void loadIntents() {
        System.out.println("Loading dynamic intents from DB...");

        cache = intentRepo.findAll().stream()
                .filter(IntentEntity::isActive)
                .collect(Collectors.toMap(
                        IntentEntity::getIntentType,
                        this::toDefinition
                ));

        System.out.println("Loaded " + cache.size() + " intents.");
    }

    private IntentDefinition toDefinition(IntentEntity entity) {
        return new IntentDefinition(
                IntentType.valueOf(entity.getIntentType()),
                entity.getDescription(),
                List.of(entity.getSampleQuestions().split(";")),
                entity.getSqlQuery(),
                entity.getParameters() == null || entity.getParameters().isBlank()
                        ? List.of()
                        : List.of(entity.getParameters().split(","))
        );
    }

    public List<IntentDefinition> allIntents() {
        return List.copyOf(cache.values());
    }

    public Optional<IntentDefinition> findByType(IntentType type) {
        return Optional.ofNullable(cache.get(type.name()));
    }

    public void refresh() {
        loadIntents();
    }
}

package com.recon365.ai.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.recon365.ai.entity.IntentEntity;
import com.recon365.ai.intent.IntentCatalog;
import com.recon365.ai.repository.IntentRepository;

@RestController
@RequestMapping("/api/admin/intents")
public class IntentAdminController {

    private final IntentRepository repo;
    private final IntentCatalog catalog;

    public IntentAdminController(IntentRepository repo, IntentCatalog catalog) {
        this.repo = repo;
        this.catalog = catalog;
    }

    @PostMapping("/add")
    public String add(@RequestBody IntentEntity entity) {
        repo.save(entity);
        catalog.refresh();
        return "Intent added successfully!";
    }
}

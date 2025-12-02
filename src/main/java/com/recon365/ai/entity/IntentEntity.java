package com.recon365.ai.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ai_intents")
public class IntentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String intentType;

    private String description;

    @Column(length = 5000)
    private String sampleQuestions;

    @Column(length = 5000)
    private String sqlQuery;

    private String parameters;

    @Column(name = "is_active")
    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
		this.id = id;
	}

	public String getIntentType() {
        return intentType;
    }

    public void setIntentType(String intentType) {
        this.intentType = intentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSampleQuestions() {
        return sampleQuestions;
    }

    public void setSampleQuestions(String sampleQuestions) {
        this.sampleQuestions = sampleQuestions;
    }

    public String getSqlQuery() {
        return sqlQuery;
    }

    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

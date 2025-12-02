package com.recon365.ai.repository;

import com.recon365.ai.entity.IntentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntentRepository extends JpaRepository<IntentEntity, Long> {

    Optional<IntentEntity> findByIntentType(String type);
}

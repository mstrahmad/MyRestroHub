package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdempotencyRepository extends JpaRepository<IdempotencyEntity, String> {
    Optional<IdempotencyEntity> findByIdempotencyKeyAndTenantId(String idempotencyKey, String tenantId);
}
package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<TenantEntity, String> {
    Optional<TenantEntity> findByEmail(String email);
    Optional<TenantEntity> findByTenantId(String tenantId);
}
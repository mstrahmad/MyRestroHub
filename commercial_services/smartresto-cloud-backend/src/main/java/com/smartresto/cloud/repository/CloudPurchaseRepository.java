package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.CloudPurchaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudPurchaseRepository extends JpaRepository<CloudPurchaseEntity, String> {
    List<CloudPurchaseEntity> findByTenantId(String tenantId);
}
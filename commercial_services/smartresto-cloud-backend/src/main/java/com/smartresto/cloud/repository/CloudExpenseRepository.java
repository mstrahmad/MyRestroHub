package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.CloudExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudExpenseRepository extends JpaRepository<CloudExpenseEntity, String> {
    List<CloudExpenseEntity> findByTenantId(String tenantId);
}
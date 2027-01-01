package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.CloudRawMaterialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudRawMaterialRepository extends JpaRepository<CloudRawMaterialEntity, String> {
    List<CloudRawMaterialEntity> findByTenantId(String tenantId);
}
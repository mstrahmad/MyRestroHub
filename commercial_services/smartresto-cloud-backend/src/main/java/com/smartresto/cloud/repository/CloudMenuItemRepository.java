package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.CloudMenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudMenuItemRepository extends JpaRepository<CloudMenuItemEntity, String> {
    List<CloudMenuItemEntity> findByTenantId(String tenantId);
}
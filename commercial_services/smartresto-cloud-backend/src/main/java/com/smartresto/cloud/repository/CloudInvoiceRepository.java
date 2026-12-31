package com.smartresto.cloud.repository;

import com.smartresto.cloud.entity.CloudInvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudInvoiceRepository extends JpaRepository<CloudInvoiceEntity, String> {
    List<CloudInvoiceEntity> findByTenantId(String tenantId);
}
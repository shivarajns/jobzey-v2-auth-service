package com.jobzey.auth.repository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.jobzey.auth.entity.SecurityAuditLogEntity;

@Repository
public interface SecurityAuditLogRepository extends JpaRepository<SecurityAuditLogEntity, UUID> {
    List<SecurityAuditLogEntity> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);
    List<SecurityAuditLogEntity> findAllByEventTypeOrderByCreatedAtDesc(String eventType);
}

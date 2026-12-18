package de.ityreh.vilicus.identity.internal.repository;

import de.ityreh.vilicus.identity.internal.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}

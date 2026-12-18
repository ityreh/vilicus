package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.internal.domain.AuditAction;
import de.ityreh.vilicus.identity.internal.domain.AuditLog;
import de.ityreh.vilicus.identity.internal.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

/** Thin audit trail: one row per sensitive identity mutation. */
@Service
public class AuditService {

    private final AuditLogRepository auditLogs;

    public AuditService(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    public void record(Long actorMemberId, AuditAction action, String targetType, Long targetId, String detail) {
        auditLogs.save(AuditLog.builder()
                .actorMemberId(actorMemberId)
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .detail(detail)
                .build());
    }
}

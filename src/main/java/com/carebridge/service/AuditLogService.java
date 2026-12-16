package com.carebridge.service;

import com.carebridge.entity.AuditLog;
import com.carebridge.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public AuditLog logAction(String userIdentifier, String userRole, String action, String entityName, String entityId, String ipAddress, String details) {
        AuditLog log = new AuditLog(userIdentifier, userRole, action, entityName, entityId, ipAddress, details);
        return auditLogRepository.save(log);
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }
}

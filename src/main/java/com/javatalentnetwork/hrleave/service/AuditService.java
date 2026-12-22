package com.javatalentnetwork.hrleave.service;

import com.javatalentnetwork.hrleave.domain.AuditEvent;
import com.javatalentnetwork.hrleave.repository.AuditEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional
    public void record(String entityType, Long entityId, String action, Long actorId, String detail) {
        auditEventRepository.save(new AuditEvent(entityType, entityId, action, actorId, detail));
    }

    @Transactional(readOnly = true)
    public Page<AuditEvent> listForEntity(String entityType, Long entityId, Pageable pageable) {
        return auditEventRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
    }
}
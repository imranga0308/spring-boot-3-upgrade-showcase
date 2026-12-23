package com.javatalentnetwork.hrleave.web;

import com.javatalentnetwork.hrleave.domain.AuditEvent;
import com.javatalentnetwork.hrleave.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public Page<AuditEvent> list(@RequestParam String entityType,
                                 @RequestParam Long entityId,
                                 @PageableDefault(size = 50) Pageable pageable) {
        return auditService.listForEntity(entityType, entityId, pageable);
    }
}
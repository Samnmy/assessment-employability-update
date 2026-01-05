package com.example.projectmanagement.infrastructure.adapter.out.audit;

import com.example.projectmanagement.domain.ports.out.AuditLogPort;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ConsoleAuditLogAdapter implements AuditLogPort {
    @Override
    public void register(String action, UUID entityId) {
        log.info("AUDIT LOG -> Action: {}, EntityId: {}", action, entityId);
    }
}

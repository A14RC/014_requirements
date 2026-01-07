package com.gym.membership.services

import com.gym.membership.entities.AuditLog
import com.gym.membership.repositories.AuditLogRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuditService(
    private val auditLogRepository: AuditLogRepository
) {
    @Transactional
    fun logAction(
        entityName: String,
        entityId: Long,
        action: String,
        oldValue: String?,
        newValue: String?,
        reason: String?
    ) {
        val log = AuditLog(
            entityName = entityName,
            entityId = entityId,
            action = action,
            oldValue = oldValue,
            newValue = newValue,
            reason = reason
        )
        auditLogRepository.save(log)
    }
}
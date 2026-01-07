package com.gym.membership.repositories

import com.gym.membership.entities.AuditLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AuditLogRepository : JpaRepository<AuditLog, Long> {
    fun findByEntityNameAndEntityId(entityName: String, entityId: Long): List<AuditLog>
}
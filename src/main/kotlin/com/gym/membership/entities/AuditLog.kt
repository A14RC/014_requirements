package com.gym.membership.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "audit_logs")
data class AuditLog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "entity_name", nullable = false)
    val entityName: String, // Ej: "Membership"

    @Column(name = "entity_id", nullable = false)
    val entityId: Long,

    @Column(nullable = false)
    val action: String, // Ej: "STATUS_CHANGE"

    @Column(name = "old_value")
    val oldValue: String?, // Ej: "ACTIVE"

    @Column(name = "new_value")
    val newValue: String?, // Ej: "SUSPENDED"

    @Column(name = "reason")
    val reason: String?, // "Falta de pago"

    @Column(nullable = false)
    val timestamp: LocalDateTime = LocalDateTime.now()
)
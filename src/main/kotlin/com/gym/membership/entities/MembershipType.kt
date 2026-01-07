package com.gym.membership.entities

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "membership_types")
data class MembershipType(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val name: String, // Ej: "ANUAL", "MENSUAL"

    @Column(nullable = false)
    val price: BigDecimal,

    @Column(nullable = false)
    val durationDays: Int, // 30, 365, etc.

    @Column(nullable = false)
    var active: Boolean = true // Para soft-delete según requerimiento
)
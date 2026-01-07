package com.gym.membership.entities

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "payments")
data class Payment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membership_id", nullable = false)
    val membership: Membership,

    @Column(nullable = false)
    val amount: BigDecimal,

    @Column(nullable = false)
    val paymentDate: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val paymentMethod: String // CASH, CREDIT_CARD
)
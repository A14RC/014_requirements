package com.gym.membership.repositories

import com.gym.membership.entities.Payment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PaymentRepository : JpaRepository<Payment, Long> {
    fun findByMembershipId(membershipId: Long): List<Payment>
}
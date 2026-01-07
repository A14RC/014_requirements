package com.gym.membership.services

import com.gym.membership.entities.Payment
import com.gym.membership.repositories.MembershipRepository
import com.gym.membership.repositories.PaymentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val membershipRepository: MembershipRepository
) {
    @Transactional
    fun registerPayment(membershipId: Long, amount: BigDecimal, method: String): Payment {
        val membership = membershipRepository.findById(membershipId)
            .orElseThrow { RuntimeException("Membership not found") }

        // REQUISITO: No se puede pagar membresía cancelada [Source: 11]
        if (membership.status.name == "CANCELLED") {
            throw IllegalStateException("Cannot register payment for a CANCELLED membership")
        }

        val payment = Payment(
            membership = membership,
            amount = amount,
            paymentMethod = method
        )

        return paymentRepository.save(payment)
    }
}
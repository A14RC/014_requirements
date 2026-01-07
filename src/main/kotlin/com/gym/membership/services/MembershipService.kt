package com.gym.membership.services

import com.gym.membership.entities.Membership
import com.gym.membership.entities.MembershipStatus
import com.gym.membership.repositories.MembershipRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class MembershipService(
    private val membershipRepository: MembershipRepository,
    private val clientService: ClientService,
    private val membershipTypeService: MembershipTypeService,
    private val auditService: AuditService
) {


    fun getExpiringMemberships(days: Long): List<Membership> {
        val today = LocalDate.now()
        val futureDate = today.plusDays(days)
        return membershipRepository.findByStatusAndEndDateBetween(
            MembershipStatus.ACTIVE,
            today,
            futureDate
        )
    }

    @Transactional
    fun createMembership(clientId: Long, typeId: Long): Membership {

        if (membershipRepository.existsByClientIdAndStatus(clientId, MembershipStatus.ACTIVE)) {
            throw IllegalStateException("Client already has an ACTIVE membership")
        }

        val client = clientService.getClientById(clientId)
        val type = membershipTypeService.getTypeById(typeId)

        if (!type.active) {
            throw IllegalStateException("Cannot assign an inactive membership type")
        }


        val startDate = LocalDate.now()
        val endDate = startDate.plusDays(type.durationDays.toLong())

        val newMembership = Membership(
            client = client,
            membershipType = type,
            startDate = startDate,
            endDate = endDate,
            status = MembershipStatus.ACTIVE
        )

        val saved = membershipRepository.save(newMembership)

        // 3. Auditoría
        auditService.logAction(
            entityName = "Membership",
            entityId = saved.id!!,
            action = "CREATE",
            oldValue = null,
            newValue = "ACTIVE",
            reason = "Initial subscription"
        )

        return saved
    }

    @Transactional
    fun updateStatus(membershipId: Long, newStatus: MembershipStatus, reason: String): Membership {
        val membership = membershipRepository.findById(membershipId)
            .orElseThrow { RuntimeException("Membership not found") }

        val oldStatus = membership.status.name
        membership.status = newStatus

        val saved = membershipRepository.save(membership)

        // Auditoría de cambio de estado
        auditService.logAction(
            entityName = "Membership",
            entityId = saved.id!!,
            action = "STATUS_CHANGE",
            oldValue = oldStatus,
            newValue = newStatus.name,
            reason = reason
        )

        return saved
    }
}
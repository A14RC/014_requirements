package com.gym.membership.repositories

import com.gym.membership.entities.Membership
import com.gym.membership.entities.MembershipStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface MembershipRepository : JpaRepository<Membership, Long> {
    fun existsByClientIdAndStatus(clientId: Long, status: MembershipStatus): Boolean

    fun findByStatusAndEndDateBetween(
        status: MembershipStatus,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<Membership>

    fun findByClientId(clientId: Long): List<Membership>
}
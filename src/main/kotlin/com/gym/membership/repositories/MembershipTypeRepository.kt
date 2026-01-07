package com.gym.membership.repositories

import com.gym.membership.entities.MembershipType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MembershipTypeRepository : JpaRepository<MembershipType, Long> {
    fun findByActiveTrue(): List<MembershipType>
}
package com.gym.membership.services

import com.gym.membership.entities.MembershipType
import com.gym.membership.repositories.MembershipTypeRepository
import org.springframework.stereotype.Service

@Service
class MembershipTypeService(
    private val membershipTypeRepository: MembershipTypeRepository
) {
    fun getActiveTypes(): List<MembershipType> {
        return membershipTypeRepository.findByActiveTrue()
    }

    fun getTypeById(id: Long): MembershipType {
        return membershipTypeRepository.findById(id)
            .orElseThrow { RuntimeException("Membership Type not found") }
    }

    fun createType(type: MembershipType): MembershipType {
        return membershipTypeRepository.save(type)
    }
}
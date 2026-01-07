package com.gym.membership.repositories

import com.gym.membership.entities.Client
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ClientRepository : JpaRepository<Client, Long> {
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): Client?
}
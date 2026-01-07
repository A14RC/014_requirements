package com.gym.membership.services

import com.gym.membership.entities.Client
import com.gym.membership.repositories.ClientRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ClientService(
    private val clientRepository: ClientRepository
) {
    fun getAllClients(): List<Client> = clientRepository.findAll()

    fun getClientById(id: Long): Client {
        return clientRepository.findById(id)
            .orElseThrow { RuntimeException("Client not found with id: $id") }
    }

    @Transactional
    fun createClient(client: Client): Client {
        if (clientRepository.existsByEmail(client.email)) {
            throw IllegalArgumentException("Email already exists: ${client.email}")
        }
        return clientRepository.save(client)
    }
}
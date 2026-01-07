package com.gym.membership.controllers

import com.gym.membership.dtos.CreateClientDto
import com.gym.membership.entities.Client
import com.gym.membership.services.ClientService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/clients")
class ClientController(
    private val clientService: ClientService
) {

    // GET ALL CLIENTS
    @GetMapping
    fun getAll(): ResponseEntity<List<Client>> {
        return ResponseEntity.ok(clientService.getAllClients())
    }

    // CREATE CLIENT
    @PostMapping
    fun create(@RequestBody dto: CreateClientDto): ResponseEntity<Client> {
        val client = Client(
            firstName = dto.firstName,
            lastName = dto.lastName,
            email = dto.email,
            phone = dto.phone
        )
        return ResponseEntity.ok(clientService.createClient(client))
    }
}
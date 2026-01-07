package com.gym.membership.controllers

import com.gym.membership.entities.MembershipType
import com.gym.membership.services.MembershipTypeService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/membership-types")
class MembershipTypeController(
    private val membershipTypeService: MembershipTypeService
) {

    // GET ACTIVE TYPES
    @GetMapping
    fun getActiveTypes(): ResponseEntity<List<MembershipType>> {
        return ResponseEntity.ok(membershipTypeService.getActiveTypes())
    }

    // CREATE TYPE (Para configuración inicial)
    @PostMapping
    fun create(@RequestBody type: MembershipType): ResponseEntity<MembershipType> {
        return ResponseEntity.ok(membershipTypeService.createType(type))
    }
}
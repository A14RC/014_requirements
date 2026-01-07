package com.gym.membership.controllers

import com.gym.membership.dtos.CreateMembershipDto
import com.gym.membership.dtos.UpdateStatusDto
import com.gym.membership.entities.Membership
import com.gym.membership.services.MembershipService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/memberships")
class MembershipController(
    private val membershipService: MembershipService
) {

    // CREATE MEMBERSHIP
    @PostMapping
    fun create(@RequestBody dto: CreateMembershipDto): ResponseEntity<Membership> {
        return ResponseEntity.ok(
            membershipService.createMembership(dto.clientId, dto.typeId)
        )
    }

    // REPORT: EXPIRING SOON
    @GetMapping("/expiring")
    fun getExpiring(@RequestParam(defaultValue = "7") days: Long): ResponseEntity<List<Membership>> {
        return ResponseEntity.ok(membershipService.getExpiringMemberships(days))
    }

    // UPDATE STATUS
    @PutMapping("/{id}/status")
    fun updateStatus(
        @PathVariable id: Long,
        @RequestBody dto: UpdateStatusDto
    ): ResponseEntity<Membership> {
        return ResponseEntity.ok(
            membershipService.updateStatus(id, dto.status, dto.reason)
        )
    }
}
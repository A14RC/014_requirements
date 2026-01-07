package com.gym.membership.controllers

import com.gym.membership.dtos.CreatePaymentDto
import com.gym.membership.entities.Payment
import com.gym.membership.services.PaymentService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(
    private val paymentService: PaymentService
) {

    // REGISTER PAYMENT
    @PostMapping
    fun registerPayment(@RequestBody dto: CreatePaymentDto): ResponseEntity<Payment> {
        return ResponseEntity.ok(
            paymentService.registerPayment(dto.membershipId, dto.amount, dto.method)
        )
    }
}
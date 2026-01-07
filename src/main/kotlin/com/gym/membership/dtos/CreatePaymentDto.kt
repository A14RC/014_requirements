package com.gym.membership.dtos

import java.math.BigDecimal

data class CreatePaymentDto(
    val membershipId: Long,
    val amount: BigDecimal,
    val method: String
)
package com.gym.membership.dtos

import com.gym.membership.entities.MembershipStatus

data class UpdateStatusDto(
    val status: MembershipStatus,
    val reason: String
)
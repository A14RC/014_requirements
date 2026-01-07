package com.gym.membership.dtos

data class CreateMembershipDto(
    val clientId: Long,
    val typeId: Long
)
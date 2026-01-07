package com.gym.membership.dtos

data class CreateClientDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)
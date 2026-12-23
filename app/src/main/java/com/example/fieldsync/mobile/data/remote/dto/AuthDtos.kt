package com.example.fieldsync.mobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email : String, val password : String)
@Serializable
data class RegiserRequest(val email : String, val password : String, val orgName : String)
@Serializable
data class AuthResponse(val token : String) {
}
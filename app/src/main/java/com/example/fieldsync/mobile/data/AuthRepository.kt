package com.example.fieldsync.mobile.data

import com.example.fieldsync.mobile.data.local.TokenStore
import com.example.fieldsync.mobile.data.remote.FieldSyncApi
import com.example.fieldsync.mobile.data.remote.dto.LoginRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(private val api: FieldSyncApi, private val tokenStore: TokenStore) {
    val isLoggedIn: Flow<Boolean> = tokenStore.token.map { it != null }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val response = api.login(LoginRequest(email, password))
        tokenStore.save(response.token)
    }
    suspend fun logout() = tokenStore.clear()
}
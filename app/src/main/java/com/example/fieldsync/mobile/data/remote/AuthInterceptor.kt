package com.example.fieldsync.mobile.data.remote

import com.example.fieldsync.mobile.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        if(request.url.encodedPath.contains("/api/auth/")){
            return chain.proceed(request)
        }
        val token = runBlocking { tokenStore.current() }
        val authed = if(token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(authed)
    }
}
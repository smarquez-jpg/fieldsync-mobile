package com.example.fieldsync.mobile.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "auth")

@Singleton
class TokenStore @Inject constructor(@ApplicationContext context: Context) {
    private val ds = context.dataStore
    private val keyJwt = stringPreferencesKey("jwt")

    val token: Flow<String?> = ds.data.map {it[keyJwt]}

    suspend fun save(token : String) = ds.edit { it[keyJwt] = token }.let{}
    suspend fun current(): String? = token.first()
    suspend fun clear() = ds.edit { it.remove(keyJwt) }.let {  }
}
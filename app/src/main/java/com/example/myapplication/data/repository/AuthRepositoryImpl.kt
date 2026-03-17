package com.example.myapplication.data.repository


import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.data.api.DummyApi
import com.example.myapplication.data.dto.LoginRequest
import com.example.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")
class AuthRepositoryImpl(
    private val api: DummyApi,
    private val context: Context
) : AuthRepository {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    override suspend fun login(username: String, password: String): Result<String> = runCatching {
        val response = api.login(LoginRequest(username, password))
        val token = response.accessToken
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
        context.dataStore.data
            .first { prefs -> prefs[TOKEN_KEY] == token }
        Log.d("RRR", "Токен успешно сохранён и подтверждён: $token")
        token
    }

    override suspend fun getToken(): String? {
        val token = context.dataStore.data.first()[TOKEN_KEY]
        Log.d("RRR", "Прочитан токен: $token")
        return token
    }

    override suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
        }
        Log.d("RRR", "Токен очищен")
    }

}
package com.example.ecologiactividad.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ecologiactividad.model.EcoActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "eco_logs")

class DataStoreManager(private val context: Context) {
    private val gson = Gson()
    private val LOGS_KEY = stringPreferencesKey("activities_list")

    val activitiesFlow: Flow<List<EcoActivity>> = context.dataStore.data.map { preferences ->
        val json = preferences[LOGS_KEY] ?: "[]"
        val type = object : TypeToken<List<EcoActivity>>() {}.type
        gson.fromJson(json, type)
    }

    suspend fun saveActivity(activity: EcoActivity) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[LOGS_KEY] ?: "[]"
            val type = object : TypeToken<MutableList<EcoActivity>>() {}.type
            val currentList: MutableList<EcoActivity> = gson.fromJson(currentJson, type)
            
            currentList.add(0, activity)
            preferences[LOGS_KEY] = gson.toJson(currentList)
        }
    }
}

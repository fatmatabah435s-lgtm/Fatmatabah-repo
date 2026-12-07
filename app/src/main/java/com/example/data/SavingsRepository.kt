package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SavingsGoal
import com.example.model.SavingsStoreData
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.savingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "bmk_savings_store")

class SavingsRepository(private val dataStore: DataStore<Preferences>) {

  val storeDataFlow: Flow<SavingsStoreData> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
      }
      .map { prefs -> decodeFromPreferences(prefs) }

  suspend fun saveStoreData(goals: List<SavingsGoal>, selectedGoalId: String?) {
    val encoded = SavingsJsonCodec.encodeGoals(goals)
    dataStore.edit { prefs ->
      prefs[KEY_GOALS_JSON] = encoded
      if (selectedGoalId != null) {
        prefs[KEY_SELECTED_GOAL_ID] = selectedGoalId
      } else {
        prefs.remove(KEY_SELECTED_GOAL_ID)
      }
    }
  }

  suspend fun updateStore(transform: (SavingsStoreData) -> SavingsStoreData): SavingsStoreData {
    var result = SavingsStoreData()
    dataStore.edit { prefs ->
      val current = decodeFromPreferences(prefs)
      val updated = transform(current)
      result = updated
      prefs[KEY_GOALS_JSON] = SavingsJsonCodec.encodeGoals(updated.goals)
      if (updated.selectedGoalId != null) {
        prefs[KEY_SELECTED_GOAL_ID] = updated.selectedGoalId
      } else {
        prefs.remove(KEY_SELECTED_GOAL_ID)
      }
    }
    return result
  }

  suspend fun setSelectedGoalId(goalId: String?) {
    dataStore.edit { prefs ->
      if (goalId != null) {
        prefs[KEY_SELECTED_GOAL_ID] = goalId
      } else {
        prefs.remove(KEY_SELECTED_GOAL_ID)
      }
    }
  }

  private fun decodeFromPreferences(prefs: Preferences): SavingsStoreData {
    val goalsJson = prefs[KEY_GOALS_JSON].orEmpty()
    val selectedId = prefs[KEY_SELECTED_GOAL_ID]
    val goals = SavingsJsonCodec.decodeGoals(goalsJson)
    val resolvedSelectedId =
      when {
        goals.isEmpty() -> null
        selectedId != null && goals.any { it.id == selectedId } -> selectedId
        else -> goals.first().id
      }
    return SavingsStoreData(goals = goals, selectedGoalId = resolvedSelectedId)
  }

  companion object {
    private val KEY_GOALS_JSON = stringPreferencesKey("goals_json")
    private val KEY_SELECTED_GOAL_ID = stringPreferencesKey("selected_goal_id")
  }
}

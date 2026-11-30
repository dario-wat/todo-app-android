package com.example.todo

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey

@Serializable data class ListKey(val listId: String) : NavKey

@Serializable data object SettingsKey : NavKey

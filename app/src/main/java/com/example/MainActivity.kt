package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.HabitRepository
import com.example.ui.SermefHabitosApp
import com.example.ui.viewmodel.SermefHabitosViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = HabitRepository(
            categoryDao = database.categoryDao(),
            habitDao = database.habitDao(),
            sessionLogDao = database.sessionLogDao(),
            achievementRuleDao = database.achievementRuleDao()
        )
        val preferences = PreferencesRepository(applicationContext)
        val factory = SermefHabitosViewModel.Factory(repository, preferences)

        setContent {
            val appViewModel: SermefHabitosViewModel = viewModel(factory = factory)
            SermefHabitosApp(viewModel = appViewModel)
        }
    }
}

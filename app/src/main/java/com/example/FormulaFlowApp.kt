package com.example

import android.app.Application
import com.example.data.FormulaRepository
import com.example.data.local.FormulaFlowDatabase
import com.example.data.prefs.UserPreferencesRepository
import com.example.notifications.RevisionReminderScheduler

class FormulaFlowApp : Application() {
    lateinit var database: FormulaFlowDatabase
        private set
    lateinit var repository: FormulaRepository
        private set
    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = FormulaFlowDatabase.getInstance(this)
        repository = FormulaRepository(database)
        preferencesRepository = UserPreferencesRepository(this)
        RevisionReminderScheduler.ensureChannel(this)
    }
}

package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.McRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class McApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { McRepository(database.mcDao()) }
}

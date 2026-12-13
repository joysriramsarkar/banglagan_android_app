package com.example.banglagan

import android.app.Application
import com.example.banglagan.data.AppDatabase
import com.example.banglagan.data.SongRepository
import com.example.banglagan.data.ensureSeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BanglaGanApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    val repository: SongRepository by lazy { SongRepository(database.songDao()) }

    override fun onCreate() {
        super.onCreate()
        // Controlled seeding (idempotent): replaces the old Room onCreate
        // callback that depended on the singleton instance being assigned.
        applicationScope.launch {
            ensureSeedData(database.songDao())
        }
    }
}

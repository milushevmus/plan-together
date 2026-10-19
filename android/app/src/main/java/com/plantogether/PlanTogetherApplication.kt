package com.plantogether

import android.app.Application
import androidx.room.Room
import com.plantogether.data.SessionDatabase
import com.plantogether.data.SessionRepository

class PlanTogetherApplication : Application() {
    val repository by lazy {
        SessionRepository(Room.databaseBuilder(this, SessionDatabase::class.java, "plan-together.db").build().sessions())
    }
}

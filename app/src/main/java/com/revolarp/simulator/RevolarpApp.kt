package com.revolarp.simulator

import android.app.Application
import com.revolarp.simulator.data.RevolarpRepository

class RevolarpApp : Application() {
    lateinit var repository: RevolarpRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = RevolarpRepository(this)
    }
}

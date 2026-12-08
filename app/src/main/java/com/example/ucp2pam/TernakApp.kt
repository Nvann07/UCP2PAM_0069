package com.example.ucp2pam



import android.app.Application
import com.example.ucp2pam.di.AppContainer

class TernakApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

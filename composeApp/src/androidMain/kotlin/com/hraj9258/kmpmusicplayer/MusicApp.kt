package com.hraj9258.kmpmusicplayer

import android.app.Application
import com.hraj9258.kmpmusicplayer.di.initKoin
import org.koin.android.ext.koin.androidContext

class MusicApp: Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin{
            androidContext(this@MusicApp)
        }
    }
}
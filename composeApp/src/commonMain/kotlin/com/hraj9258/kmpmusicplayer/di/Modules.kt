package com.hraj9258.kmpmusicplayer.di

import com.hraj9258.kmpmusicplayer.BuildConfig
import com.hraj9258.kmpmusicplayer.core.data.HttpClientFactory
import com.hraj9258.kmpmusicplayer.music.data.cache.Database
import com.hraj9258.kmpmusicplayer.music.data.network.MusicApiService
import com.hraj9258.kmpmusicplayer.music.data.repository.TrackRepository
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.TrackListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

expect val platformModule: Module

val SharedModules = module{

    single<String>(qualifier = named("CLIENT_ID")) { BuildConfig.CLIENT_ID }
    single{
        HttpClientFactory.create(get())
    }

    single{
        MusicApiService(get(), get(qualifier = named("CLIENT_ID")))
    }


    single{
        Database(get())
    }

    single{
        TrackRepository(get(),get())
    }

    viewModelOf(::TrackListViewModel)
}
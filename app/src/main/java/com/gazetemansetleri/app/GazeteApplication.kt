package com.gazetemansetleri.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.gazetemansetleri.app.data.NewspaperRepository

class GazeteApplication : Application(), ImageLoaderFactory {

    lateinit var repository: NewspaperRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = NewspaperRepository(this)
    }

    override fun newImageLoader(): ImageLoader = repository.imageLoader
}

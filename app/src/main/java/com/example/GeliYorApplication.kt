package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.core.ui.GELIYOR_OFFICIAL_LOGO_URL
import com.example.data.remote.RemoteApiClient

class GeliYorApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        RemoteApiClient.init(this)

        // Pre-warm official site logo into memory & disk cache at launch
        val loader = newImageLoader()
        val logoPrefetch = ImageRequest.Builder(this)
            .data(GELIYOR_OFFICIAL_LOGO_URL)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
        loader.enqueue(logoPrefetch)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { RemoteApiClient.okHttp }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("geliyor_image_cache"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}

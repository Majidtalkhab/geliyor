package com.example.data.local

import android.content.Context
import android.webkit.WebStorage
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.example.data.model.CourseItem
import com.example.data.model.StoreProduct
import com.example.data.remote.RemoteApiClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class CachedCoursesEnvelope(
    val cachedAtMillis: Long = 0L,
    val items: List<CourseItem> = emptyList(),
)

data class CachedProductsEnvelope(
    val cachedAtMillis: Long = 0L,
    val items: List<StoreProduct> = emptyList(),
)

class CatalogDiskCache(context: Context) {
    private val appContext = context.applicationContext
    private val cacheRoot = File(appContext.filesDir, "geliyor_catalog_cache").apply { mkdirs() }
    private val coursesFile = File(cacheRoot, "courses_cache.json")
    private val productsFile = File(cacheRoot, "products_cache.json")

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val coursesAdapter = moshi.adapter(CachedCoursesEnvelope::class.java)
    private val productsAdapter = moshi.adapter(CachedProductsEnvelope::class.java)

    fun readCourses(): CachedCoursesEnvelope? {
        if (!coursesFile.exists()) return null
        return runCatching {
            coursesAdapter.fromJson(coursesFile.readText())
        }.getOrNull()?.takeIf { it.items.isNotEmpty() }
    }

    fun writeCourses(items: List<CourseItem>) {
        if (items.isEmpty()) return
        runCatching {
            val envelope = CachedCoursesEnvelope(
                cachedAtMillis = System.currentTimeMillis(),
                items = items,
            )
            coursesFile.writeText(coursesAdapter.toJson(envelope))
        }
    }

    fun readProducts(): CachedProductsEnvelope? {
        if (!productsFile.exists()) return null
        return runCatching {
            productsAdapter.fromJson(productsFile.readText())
        }.getOrNull()?.takeIf { it.items.isNotEmpty() }
    }

    fun writeProducts(items: List<StoreProduct>) {
        if (items.isEmpty()) return
        runCatching {
            val envelope = CachedProductsEnvelope(
                cachedAtMillis = System.currentTimeMillis(),
                items = items,
            )
            productsFile.writeText(productsAdapter.toJson(envelope))
        }
    }

    fun clearCatalogFiles() {
        runCatching { coursesFile.delete() }
        runCatching { productsFile.delete() }
    }

    companion object {
        suspend fun computeTotalCacheBytes(context: Context): Long = withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val dirs = listOf(
                File(app.cacheDir, "geliyor_image_cache"),
                File(app.cacheDir, "geliyor_http_cache"),
                File(app.cacheDir, "geliyor_web_snapshots"),
                File(app.filesDir, "geliyor_catalog_cache"),
            )
            dirs.sumOf { folderSize(it) }
        }

        @OptIn(ExperimentalCoilApi::class)
        suspend fun clearAllAppCaches(context: Context) = withContext(Dispatchers.IO) {
            val app = context.applicationContext
            runCatching { app.imageLoader.memoryCache?.clear() }
            runCatching { app.imageLoader.diskCache?.clear() }
            runCatching { RemoteApiClient.clearHttpCache() }
            runCatching { File(app.cacheDir, "geliyor_web_snapshots").deleteRecursively() }
            runCatching { File(app.filesDir, "geliyor_catalog_cache").deleteRecursively() }
            withContext(Dispatchers.Main) {
                runCatching { WebStorage.getInstance().deleteAllData() }
            }
        }

        private fun folderSize(file: File): Long {
            if (!file.exists()) return 0L
            if (file.isFile) return file.length()
            return file.listFiles()?.sumOf { folderSize(it) } ?: 0L
        }
    }
}

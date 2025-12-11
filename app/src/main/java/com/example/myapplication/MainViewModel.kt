package com.example.myapplication

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.apollographql.cache.normalized.CacheManager
import com.apollographql.cache.normalized.api.CacheHeaders
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.api.DefaultCacheKeyGenerator
import com.apollographql.cache.normalized.api.DefaultCacheResolver
import com.apollographql.cache.normalized.api.DefaultRecordMerger
import com.apollographql.cache.normalized.api.Record
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
  fun createDb() {
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        doCreateDb()
      }
    }
  }

  private suspend fun doCreateDb() {
    application.openOrCreateDatabase("database2.db", Context.MODE_PRIVATE, null).close()
    val cacheManager = CacheManager(
      SqlNormalizedCacheFactory(application.getDatabasePath("database2.db").absolutePath),
      cacheKeyGenerator = DefaultCacheKeyGenerator,
      cacheResolver = DefaultCacheResolver
    )
    cacheManager.accessCache { cache ->
      cache.merge(
        record = Record(CacheKey("key1"), mapOf("field1" to "value1")),
        cacheHeaders = CacheHeaders.NONE,
        recordMerger = DefaultRecordMerger,
      )
      cache.close()
    }
  }
}

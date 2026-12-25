package com.example.ads

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object AdMobConfig {
    private const val TAG = "AdMobConfig"

    /** Real AdMob App ID configured in AndroidManifest.xml */
    const val APP_ID: String = "ca-app-pub-8578270421229564~9208817627"

    /** User's production AdMob ad unit ID */
    const val RELEASE_BANNER_UNIT_ID: String = "ca-app-pub-8578270421229564/9031210889"

    /** Official Google test banner unit ID used automatically in debug builds */
    const val TEST_BANNER_UNIT_ID: String = "ca-app-pub-3940256099942544/6300978111"

    private val initialized = AtomicBoolean(false)
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun bannerUnitId(): String =
        if (BuildConfig.DEBUG) TEST_BANNER_UNIT_ID else RELEASE_BANNER_UNIT_ID

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        initScope.launch {
            runCatching {
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "MobileAds initialized: ${status.adapterStatusMap.keys}")
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds init skipped: ${err.message}")
            }
        }
    }
}

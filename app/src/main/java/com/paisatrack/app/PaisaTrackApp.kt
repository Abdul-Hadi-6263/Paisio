package com.paisatrack.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.paisatrack.app.worker.DailyCashCheckWorker
import com.paisatrack.app.worker.NotificationHelper
import com.paisatrack.app.worker.RecurringBillWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PaisaTrackApp : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        RecurringBillWorker.schedule(this)
        DailyCashCheckWorker.schedule(this)
    }
}

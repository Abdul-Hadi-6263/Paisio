package com.paisatrack.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.paisatrack.app.data.local.PaisaTrackDatabase
import com.paisatrack.app.data.local.SeedData
import com.paisatrack.app.data.repository.BudgetRepositoryImpl
import com.paisatrack.app.domain.repository.BudgetRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        databaseProvider: Provider<PaisaTrackDatabase>
    ): PaisaTrackDatabase {
        return Room.databaseBuilder(
            context,
            PaisaTrackDatabase::class.java,
            PaisaTrackDatabase.DATABASE_NAME
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        val database = databaseProvider.get()
                        database.walletDao().insertAll(SeedData.defaultWallets)
                        database.categoryDao().insertAll(SeedData.defaultCategories)
                        database.quickTemplateDao().insertAll(SeedData.defaultTemplates)
                    }
                }
            })
            .fallbackToDestructiveMigration()
            .build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository
}

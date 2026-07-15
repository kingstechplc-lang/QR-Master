package com.qrmaster.app.di

import android.content.Context
import androidx.room.Room
import com.qrmaster.app.ads.AdManager
import com.qrmaster.app.ads.AppOpenAdManager
import com.qrmaster.app.data.database.QRHistoryDao
import com.qrmaster.app.data.database.QRMasterDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QRMasterDatabase {
        return Room.databaseBuilder(
            context,
            QRMasterDatabase::class.java,
            "qr_master_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideHistoryDao(database: QRMasterDatabase): QRHistoryDao {
        return database.qrHistoryDao()
    }

    @Provides
    @Singleton
    fun provideAdManager(): AdManager {
        return AdManager()
    }

    @Provides
    @Singleton
    fun provideAppOpenAdManager(adManager: AdManager): AppOpenAdManager {
        return AppOpenAdManager(adManager)
    }
}

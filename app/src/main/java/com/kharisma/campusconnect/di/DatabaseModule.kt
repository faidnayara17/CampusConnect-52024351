package com.kharisma.campusconnect.di

import android.content.Context
import androidx.room.Room
import com.kharisma.campusconnect.data.local.AnnouncementDao
import com.kharisma.campusconnect.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "campusconnect.db"
        ).build()
    }

    @Provides
    fun provideAnnouncementDao(database: AppDatabase): AnnouncementDao {
        return database.announcementDao()
    }
}

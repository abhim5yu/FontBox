package com.abhim5yu.fontbox.di

import android.content.Context
import androidx.room.Room
import com.abhim5yu.fontbox.data.local.CollectionDao
import com.abhim5yu.fontbox.data.local.FontBoxDatabase
import com.abhim5yu.fontbox.data.local.FontDao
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
    fun provideDatabase(@ApplicationContext context: Context): FontBoxDatabase =
        Room.databaseBuilder(context, FontBoxDatabase::class.java, "fontbox.db")
            // Pre-release app, no user data to preserve yet — see FontBoxDatabase.kt.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideFontDao(db: FontBoxDatabase): FontDao = db.fontDao()

    @Provides
    fun provideCollectionDao(db: FontBoxDatabase): CollectionDao = db.collectionDao()
}

package com.fpstudio.focusflow.di

import android.content.Context
import androidx.room.Room
import com.fpstudio.focusflow.data.local.FocusFlowDatabase
import com.fpstudio.focusflow.data.local.FocusSessionDao
import com.fpstudio.focusflow.data.remote.FocusFlowApi
import com.fpstudio.focusflow.data.repository.FocusSessionRepositoryImpl
import com.fpstudio.focusflow.data.sensor.AudioLevelTrackerImpl
import com.fpstudio.focusflow.data.sensor.MovementDetectorImpl
import com.fpstudio.focusflow.domain.repository.FocusSessionRepository
import com.fpstudio.focusflow.domain.sensor.AudioLevelTracker
import com.fpstudio.focusflow.domain.sensor.MovementDetector
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FocusFlowDatabase {
        return Room.databaseBuilder(
            context,
            FocusFlowDatabase::class.java,
            FocusFlowDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideDao(database: FocusFlowDatabase): FocusSessionDao {
        return database.focusSessionDao
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideFocusFlowApi(client: OkHttpClient): FocusFlowApi {
        return Retrofit.Builder()
            .baseUrl(FocusFlowApi.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FocusFlowApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFocusSessionRepository(
        impl: FocusSessionRepositoryImpl
    ): FocusSessionRepository

    @Binds
    @Singleton
    abstract fun bindAudioLevelTracker(
        impl: AudioLevelTrackerImpl
    ): AudioLevelTracker

    @Binds
    @Singleton
    abstract fun bindMovementDetector(
        impl: MovementDetectorImpl
    ): MovementDetector
}

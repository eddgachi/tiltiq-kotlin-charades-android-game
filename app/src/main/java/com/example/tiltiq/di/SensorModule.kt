package com.example.tiltiq.di

import android.content.Context
import android.hardware.SensorManager
import com.example.tiltiq.sensor.TiltDetector
import com.example.tiltiq.sensor.TiltDetectorImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SensorProviderModule {
    @Provides
    @Singleton
    fun provideSensorManager(@ApplicationContext context: Context): SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SensorBindModule {
    @Binds
    @Singleton
    abstract fun bindTiltDetector(impl: TiltDetectorImpl): TiltDetector
}

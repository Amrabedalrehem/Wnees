package com.reading.wnees.feature.tasbih.data.di

import com.reading.wnees.feature.tasbih.data.feedback.AndroidTasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.data.reminder.AlarmTasbihReminderScheduler
import com.reading.wnees.feature.tasbih.data.repository.TasbihRepositoryImpl
import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TasbihModule {

    @Binds
    @Singleton
    abstract fun bindTasbihRepository(impl: TasbihRepositoryImpl): TasbihRepository

    @Binds
    @Singleton
    abstract fun bindTasbihFeedbackPlayer(impl: AndroidTasbihFeedbackPlayer): TasbihFeedbackPlayer

    @Binds
    @Singleton
    abstract fun bindTasbihReminderScheduler(
        impl: AlarmTasbihReminderScheduler
    ): TasbihReminderScheduler
}

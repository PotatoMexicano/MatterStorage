package com.example.matterstorage.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import com.example.matterstorage.data.dao.DeviceDao
import com.example.matterstorage.data.dao.RoomDao
import com.example.matterstorage.data.database.AppDatabase
import com.example.matterstorage.security.DatabasePassphrase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        passphrase: DatabasePassphrase
    ): AppDatabase {
        System.loadLibrary("sqlcipher")

        val factory = SupportOpenHelperFactory(passphrase.get())

        return Room.databaseBuilder(context, AppDatabase::class.java, "matter_vault.db")
            .openHelperFactory(factory)
            .build()
    }

    @Provides
    fun provideDeviceDao(db: AppDatabase): DeviceDao = db.deviceDao()

    @Provides
    fun provideRoomDao(db: AppDatabase): RoomDao = db.roomDao()

    @Provides
    @Singleton
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

}
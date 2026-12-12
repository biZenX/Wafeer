package com.wafeer.app.data.di

import android.content.Context
import androidx.room.Room
import com.wafeer.app.data.local.AppDatabase
import com.wafeer.app.data.local.AppDatabaseMigrations
import com.wafeer.app.data.local.dao.ArchivedBudgetDao
import com.wafeer.app.data.local.dao.BudgetSettingsDao
import com.wafeer.app.data.local.dao.CategoryDao
import com.wafeer.app.data.local.dao.PaidRecurrentOccurrenceDao
import com.wafeer.app.data.local.dao.QueuedTransactionDao
import com.wafeer.app.data.local.dao.TransactionDao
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
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        val legacyPrefix = String(byteArrayOf(109, 105, 110, 117, 115)) // "minus"
        val oldDb = context.getDatabasePath("${legacyPrefix}_budget.db")
        val newDb = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        if (oldDb.exists() && !newDb.exists()) {
            runCatching {
                oldDb.copyTo(newDb, overwrite = true)
                val oldWal = java.io.File(oldDb.parentFile, "${legacyPrefix}_budget.db-wal")
                val newWal = java.io.File(newDb.parentFile, "${AppDatabase.DATABASE_NAME}-wal")
                if (oldWal.exists()) oldWal.copyTo(newWal, overwrite = true)
                val oldShm = java.io.File(oldDb.parentFile, "${legacyPrefix}_budget.db-shm")
                val newShm = java.io.File(newDb.parentFile, "${AppDatabase.DATABASE_NAME}-shm")
                if (oldShm.exists()) oldShm.copyTo(newShm, overwrite = true)
            }
        }

        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(AppDatabaseMigrations.MIGRATION_6_7)
            .addMigrations(AppDatabaseMigrations.MIGRATION_8_9)
            .addMigrations(AppDatabaseMigrations.MIGRATION_9_10)
            .addMigrations(AppDatabaseMigrations.MIGRATION_10_11)
            .addMigrations(AppDatabaseMigrations.MIGRATION_11_12)
            .addMigrations(AppDatabaseMigrations.MIGRATION_12_13)
            .addMigrations(AppDatabaseMigrations.MIGRATION_13_14)
            .addMigrations(AppDatabaseMigrations.MIGRATION_14_15)
            .addMigrations(AppDatabaseMigrations.MIGRATION_15_16)
            .addMigrations(AppDatabaseMigrations.MIGRATION_16_17)
            .addMigrations(AppDatabaseMigrations.MIGRATION_17_18)
            .addMigrations(AppDatabaseMigrations.MIGRATION_18_19)
            .addMigrations(AppDatabaseMigrations.MIGRATION_19_20)
            .addMigrations(AppDatabaseMigrations.MIGRATION_20_21)
            .addMigrations(AppDatabaseMigrations.MIGRATION_21_22)
            .addMigrations(AppDatabaseMigrations.MIGRATION_22_23)
            .addMigrations(AppDatabaseMigrations.MIGRATION_23_24)
            .addMigrations(AppDatabaseMigrations.MIGRATION_24_25)
            .build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideBudgetSettingsDao(database: AppDatabase): BudgetSettingsDao {
        return database.budgetSettingsDao()
    }

    @Provides
    fun provideArchivedBudgetDao(database: AppDatabase): ArchivedBudgetDao {
        return database.archivedBudgetDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideCategoryBudgetDao(database: AppDatabase): com.wafeer.app.data.local.dao.CategoryBudgetDao {
        return database.categoryBudgetDao()
    }

    @Provides
    fun provideQueuedTransactionDao(database: AppDatabase): QueuedTransactionDao {
        return database.queuedTransactionDao()
    }


    @Provides
    fun providePaidRecurrentOccurrenceDao(database: AppDatabase): PaidRecurrentOccurrenceDao {
        return database.paidRecurrentOccurrenceDao()
    }

    @Provides
    fun provideMicroGoalDao(database: AppDatabase): com.wafeer.app.data.local.dao.MicroGoalDao {
        return database.microGoalDao()
    }

    @Provides
    fun provideWishlistDao(database: AppDatabase): com.wafeer.app.data.local.dao.WishlistDao {
        return database.wishlistDao()
    }

    @Provides
    fun provideSavingsPocketDao(database: AppDatabase): com.wafeer.app.data.local.dao.SavingsPocketDao {
        return database.savingsPocketDao()
    }
}

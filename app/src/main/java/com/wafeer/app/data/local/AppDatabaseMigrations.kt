package com.wafeer.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object AppDatabaseMigrations {

    val MIGRATION_6_7: Migration = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN clientGeneratedId TEXT")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_transactions_clientGeneratedId ON transactions(clientGeneratedId)"
            )
        }
    }

    val MIGRATION_8_9: Migration = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS queued_transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    amount TEXT NOT NULL,
                    comment TEXT NOT NULL,
                    date INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    categoryId INTEGER
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_9_10: Migration = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN isCredit INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE queued_transactions ADD COLUMN isCredit INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE budget_settings ADD COLUMN creditCardCutoffDay INTEGER")
        }
    }

    val MIGRATION_10_11: Migration = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE budget_settings ADD COLUMN splitMode TEXT NOT NULL DEFAULT 'STATIC'"
            )
        }
    }

    val MIGRATION_11_12: Migration = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN isCreditPaid INTEGER NOT NULL DEFAULT 0")
            db.execSQL(
                "ALTER TABLE queued_transactions ADD COLUMN isCreditPaid INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    val MIGRATION_12_13: Migration = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `archived_budgets` (
                    `periodId` INTEGER NOT NULL, 
                    `totalBudget` TEXT NOT NULL, 
                    `spentAmount` TEXT NOT NULL, 
                    `startDate` INTEGER NOT NULL, 
                    `endDate` INTEGER NOT NULL, 
                    `currencyCode` TEXT NOT NULL, 
                    `periodType` TEXT NOT NULL, 
                    `createdAt` INTEGER NOT NULL, 
                    PRIMARY KEY(`periodId`)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_13_14: Migration = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE budget_settings ADD COLUMN rollOverLimit TEXT")
        }
    }

    val MIGRATION_14_15: Migration = object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `paid_recurrent_occurrences` (
                    `transactionId` INTEGER NOT NULL,
                    `occurrenceDateEpochDay` INTEGER NOT NULL,
                    `paidAt` INTEGER NOT NULL,
                    PRIMARY KEY(`transactionId`, `occurrenceDateEpochDay`)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_15_16: Migration = object : Migration(15, 16) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Transactions created before category auto-resolution existed (e.g. CSV imports,
            // which never called findOrCreateCategory) are left with categoryId = NULL even
            // though their comment holds the category name, so they always render as
            // "Uncategorized" in analytics. Back-fill a category per distinct comment and link it.
            db.execSQL(
                """
                INSERT OR IGNORE INTO category (name, isHidden, usageCount, lastUsedAt, createdAt)
                SELECT DISTINCT TRIM(comment), 0, 0, NULL, ${System.currentTimeMillis()}
                FROM transactions
                WHERE categoryId IS NULL AND TRIM(comment) != ''
                """.trimIndent()
            )
            db.execSQL(
                """
                UPDATE transactions
                SET categoryId = (
                    SELECT id FROM category WHERE category.name = TRIM(transactions.comment)
                )
                WHERE categoryId IS NULL AND TRIM(comment) != ''
                """.trimIndent()
            )
        }
    }

    val MIGRATION_19_20: Migration = object : Migration(19, 20) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `budget_settings_new` (
                    `id` INTEGER NOT NULL, 
                    `totalBudget` TEXT NOT NULL, 
                    `period` TEXT NOT NULL, 
                    `startDate` INTEGER NOT NULL, 
                    `endDate` INTEGER, 
                    `currencyCode` TEXT NOT NULL, 
                    `daysInPeriod` INTEGER NOT NULL, 
                    `rollOverEnabled` INTEGER NOT NULL, 
                    `rollOverCarryForward` INTEGER NOT NULL, 
                    `rollOverLimit` TEXT, 
                    `remainingBudgetStrategy` TEXT NOT NULL, 
                    `creditCardCutoffDay` INTEGER, 
                    `splitMode` TEXT NOT NULL, 
                    `rollOverAppliedDate` INTEGER, 
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            val cursor = db.query("PRAGMA table_info(budget_settings)")
            var hasDailyDate = false
            var hasRollOverAppliedDate = false
            while (cursor.moveToNext()) {
                val columnName = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                if (columnName == "dailyCarryForwardDate") hasDailyDate = true
                if (columnName == "rollOverAppliedDate") hasRollOverAppliedDate = true
            }
            cursor.close()

            val rollOverSource = when {
                hasRollOverAppliedDate -> "rollOverAppliedDate"
                hasDailyDate -> "dailyCarryForwardDate"
                else -> "NULL"
            }

            db.execSQL(
                """
                INSERT INTO budget_settings_new (
                    id, totalBudget, period, startDate, endDate, currencyCode, 
                    daysInPeriod, rollOverEnabled, rollOverCarryForward, rollOverLimit, 
                    remainingBudgetStrategy, creditCardCutoffDay, splitMode, rollOverAppliedDate
                )
                SELECT 
                    id, totalBudget, period, startDate, endDate, currencyCode, 
                    daysInPeriod, rollOverEnabled, rollOverCarryForward, rollOverLimit, 
                    remainingBudgetStrategy, creditCardCutoffDay, splitMode, $rollOverSource
                FROM budget_settings
                """.trimIndent()
            )

            db.execSQL("DROP TABLE budget_settings")
            db.execSQL("ALTER TABLE budget_settings_new RENAME TO budget_settings")
        }
    }

    val MIGRATION_20_21: Migration = object : Migration(20, 21) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE paid_recurrent_occurrences ADD COLUMN status TEXT NOT NULL DEFAULT 'PAID'"
            )
        }
    }

    val MIGRATION_21_22: Migration = object : Migration(21, 22) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `micro_goals` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title` TEXT NOT NULL,
                    `targetAmount` TEXT NOT NULL,
                    `savedAmount` TEXT NOT NULL DEFAULT '0',
                    `createdAt` INTEGER NOT NULL,
                    `isCompleted` INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `wishlist_items` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title` TEXT NOT NULL,
                    `price` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `coolingHours` INTEGER NOT NULL DEFAULT 48,
                    `status` TEXT NOT NULL DEFAULT 'COOLING',
                    `resolvedAt` INTEGER
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_22_23: Migration = object : Migration(22, 23) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Expand category table
            db.execSQL("ALTER TABLE category ADD COLUMN parentId INTEGER DEFAULT NULL")
            db.execSQL("ALTER TABLE category ADD COLUMN nameResKey TEXT DEFAULT NULL")
            db.execSQL("ALTER TABLE category ADD COLUMN iconName TEXT DEFAULT NULL")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_category_parentId` ON category(`parentId`)")

            // Create category_budgets table
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `category_budgets` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `categoryId` INTEGER NOT NULL,
                    `allocatedAmount` TEXT NOT NULL,
                    `periodId` INTEGER DEFAULT NULL,
                    `isRecurring` INTEGER NOT NULL DEFAULT 1,
                    `alertThresholdPercent` INTEGER DEFAULT NULL,
                    `createdAt` INTEGER NOT NULL,
                    FOREIGN KEY(`categoryId`) REFERENCES `category`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_category_budgets_categoryId` ON `category_budgets` (`categoryId`)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_category_budgets_categoryId_periodId` ON `category_budgets` (`categoryId`, `periodId`)"
            )
        }
    }

    // These four versions were reachable in earlier builds but had no migration path, so a
    // user upgrading from them hit "a migration was required but not found" at first launch.
    // Each statement is derived from the exported Room schema for the target version.
    val MIGRATION_16_17: Migration = object : Migration(16, 17) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN isAdjustment INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE queued_transactions ADD COLUMN isAdjustment INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_17_18: Migration = object : Migration(17, 18) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE queued_transactions ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        }
    }

    val MIGRATION_18_19: Migration = object : Migration(18, 19) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE budget_settings ADD COLUMN rollOverAppliedDate INTEGER DEFAULT NULL")
        }
    }

    val MIGRATION_23_24: Migration = object : Migration(23, 24) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE category ADD COLUMN limitAmount TEXT DEFAULT NULL")
            db.execSQL("ALTER TABLE category ADD COLUMN limitUnit TEXT DEFAULT NULL")
        }
    }

    val MIGRATION_24_25: Migration = object : Migration(24, 25) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN pocketId INTEGER DEFAULT NULL")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `savings_pockets` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `targetAmount` TEXT DEFAULT NULL,
                    `targetEpochDay` INTEGER DEFAULT NULL,
                    `createdAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }
}

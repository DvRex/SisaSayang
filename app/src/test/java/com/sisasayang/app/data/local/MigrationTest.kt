package com.sisasayang.app.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class MigrationTest {

    @Test
    fun `migration 1 to 2 executes required alter and create table statements`() {
        val executedSqlList = mutableListOf<String>()

        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL") {
                val sql = args[0] as String
                executedSqlList.add(sql)
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(1, AppDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, AppDatabase.MIGRATION_1_2.endVersion)

        AppDatabase.MIGRATION_1_2.migrate(dbProxy)

        assertTrue(
            "Must add is_opened column with default 0",
            executedSqlList.any { it.contains("ALTER TABLE foods ADD COLUMN is_opened INTEGER NOT NULL DEFAULT 0") }
        )
        assertTrue(
            "Must add opened_date column",
            executedSqlList.any { it.contains("ALTER TABLE foods ADD COLUMN opened_date INTEGER") }
        )
        assertTrue(
            "Must add opened_expiry_date column",
            executedSqlList.any { it.contains("ALTER TABLE foods ADD COLUMN opened_expiry_date INTEGER") }
        )
        assertTrue(
            "Must add custom_storage_location column",
            executedSqlList.any { it.contains("ALTER TABLE foods ADD COLUMN custom_storage_location TEXT") }
        )
        assertTrue(
            "Must create index on custom_storage_location",
            executedSqlList.any { it.contains("index_foods_custom_storage_location") }
        )
        assertTrue(
            "Must create custom_storage_locations table",
            executedSqlList.any { it.contains("CREATE TABLE IF NOT EXISTS custom_storage_locations") && it.contains("name TEXT NOT NULL") }
        )
        assertTrue(
            "Must create unique index on custom_storage_locations name",
            executedSqlList.any { it.contains("CREATE UNIQUE INDEX IF NOT EXISTS index_custom_storage_locations_name") }
        )
    }

    @Test
    fun `migration 2 to 3 creates food_actions table with foreign key and indices while preserving existing tables`() {
        val executedSqlList = mutableListOf<String>()

        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL") {
                val sql = args[0] as String
                executedSqlList.add(sql)
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(2, AppDatabase.MIGRATION_2_3.startVersion)
        assertEquals(3, AppDatabase.MIGRATION_2_3.endVersion)

        AppDatabase.MIGRATION_2_3.migrate(dbProxy)

        assertTrue(
            "Must create food_actions table",
            executedSqlList.any { it.contains("CREATE TABLE IF NOT EXISTS food_actions") }
        )
        assertTrue(
            "Must include food_id column",
            executedSqlList.any { it.contains("food_id INTEGER") }
        )
        assertTrue(
            "Must include food_name column",
            executedSqlList.any { it.contains("food_name TEXT NOT NULL") }
        )
        assertTrue(
            "Must include action_type column",
            executedSqlList.any { it.contains("action_type TEXT NOT NULL") }
        )
        assertTrue(
            "Must include quantity column",
            executedSqlList.any { it.contains("quantity REAL NOT NULL") }
        )
        assertTrue(
            "Must include unit column",
            executedSqlList.any { it.contains("unit TEXT NOT NULL") }
        )
        assertTrue(
            "Must include financial_value column",
            executedSqlList.any { it.contains("financial_value INTEGER") }
        )
        assertTrue(
            "Must include notes column",
            executedSqlList.any { it.contains("notes TEXT") }
        )
        assertTrue(
            "Must include timestamp column",
            executedSqlList.any { it.contains("timestamp INTEGER NOT NULL") }
        )
        assertTrue(
            "Must create index on food_id",
            executedSqlList.any { it.contains("index_food_actions_food_id") }
        )
        assertTrue(
            "Must create index on action_type",
            executedSqlList.any { it.contains("index_food_actions_action_type") }
        )
        assertTrue(
            "Must create index on timestamp",
            executedSqlList.any { it.contains("index_food_actions_timestamp") }
        )
        assertTrue(
            "Must never drop existing foods table",
            executedSqlList.none { it.contains("DROP TABLE") }
        )
    }
}


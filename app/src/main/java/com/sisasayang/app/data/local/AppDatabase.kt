package com.sisasayang.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sisasayang.app.data.local.dao.CustomStorageLocationDao
import com.sisasayang.app.data.local.dao.FoodActionDao
import com.sisasayang.app.data.local.dao.FoodDao
import com.sisasayang.app.data.local.entity.CustomStorageLocationEntity
import com.sisasayang.app.data.local.entity.FoodActionEntity
import com.sisasayang.app.data.local.entity.FoodEntity

@Database(
    entities = [
        FoodEntity::class,
        CustomStorageLocationEntity::class,
        FoodActionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun customStorageLocationDao(): CustomStorageLocationDao
    abstract fun foodActionDao(): FoodActionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Add opened package & custom location columns to foods table
                db.execSQL("ALTER TABLE foods ADD COLUMN is_opened INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE foods ADD COLUMN opened_date INTEGER")
                db.execSQL("ALTER TABLE foods ADD COLUMN opened_expiry_date INTEGER")
                db.execSQL("ALTER TABLE foods ADD COLUMN custom_storage_location TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_foods_custom_storage_location ON foods (custom_storage_location)")

                // 2. Create custom_storage_locations table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_storage_locations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_custom_storage_locations_name ON custom_storage_locations (name)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create food_actions table with foreign key cascade to foods table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS food_actions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        food_id INTEGER,
                        food_name TEXT NOT NULL,
                        action_type TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unit TEXT NOT NULL,
                        financial_value INTEGER,
                        notes TEXT,
                        timestamp INTEGER NOT NULL,
                        FOREIGN KEY (food_id) REFERENCES foods (id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_actions_food_id ON food_actions (food_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_actions_action_type ON food_actions (action_type)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_actions_timestamp ON food_actions (timestamp)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sisasayang.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

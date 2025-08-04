package com.sentuh.dsv2.data.local.db

import androidx.annotation.Keep
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sentuh.dsv2.data.local.converter.DSContentDownloadConverter
import com.sentuh.dsv2.data.local.dao.DSignageDao
import com.sentuh.dsv2.data.local.entity.model.CampaignContentEntity
import com.sentuh.dsv2.data.local.entity.model.CampaignScheduleEntity
import com.sentuh.dsv2.data.local.entity.model.DownloadContentEntity
import com.sentuh.dsv2.data.local.entity.model.MediaAnalyticItemEntity
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity
import com.sentuh.dsv2.data.local.entity.model.WebSocketEntity

/**
 * @author riezky maisyar
 */

@Database(
    entities = [
        RegisterEntity::class,
        DownloadContentEntity::class,
        WebSocketEntity::class,
        MediaAnalyticItemEntity::class,
        CampaignScheduleEntity::class,
        CampaignContentEntity::class
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4)
    ]
)
@TypeConverters(
    value = [
        DSContentDownloadConverter::class,
    ]
)
@Keep
abstract class DSignageDb : RoomDatabase() {
    abstract val dao: DSignageDao

    companion object {
        const val DB_NAME = "dsignageV2.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create campaigns_result table with all required columns
                db.execSQL("""
                CREATE TABLE IF NOT EXISTS `campaigns_result` (
                    `campaignId` INTEGER NOT NULL PRIMARY KEY,
                    `campaignName` TEXT,
                    `dateStart` TEXT,
                    `contentTemplateId` INTEGER,
                    `timeStart` TEXT,
                    `versionContentTemplate` INTEGER,
                    `dateEnd` TEXT,
                    `timeEnd` TEXT
                )
                """.trimIndent())
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Buat tabel baru dengan nama yang diinginkan dan skema yang benar
                db.execSQL("CREATE TABLE IF NOT EXISTS `RegisterEntity_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT, /* kolom lainnya */)")
                // 2. Salin data dari tabel lama ke tabel baru
                db.execSQL("INSERT INTO RegisterEntity_new (id, name /*, kolom lainnya */) SELECT id, name /*, kolom lainnya */ FROM RegisterEntity")
                // 3. Hapus tabel lama
                db.execSQL("DROP TABLE RegisterEntity")
                // 4. Ganti nama tabel baru menjadi nama tabel lama
                db.execSQL("ALTER TABLE RegisterEntity_new RENAME TO RegisterEntity")

                // Menambahkan kolom 'email' bertipe TEXT
                db.execSQL("ALTER TABLE RegisterEntity ADD COLUMN email TEXT")

                db.execSQL("""
                CREATE TABLE new_Song (
                    id INTEGER PRIMARY KEY NOT NULL,
                    name TEXT,
                    tag TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent())
                db.execSQL("""
                INSERT INTO new_Song (id, name, tag)
                SELECT id, name, tag FROM Song
                """.trimIndent())
                db.execSQL("DROP TABLE Song")
                db.execSQL("ALTER TABLE new_Song RENAME TO Song")
            }
        }
    }
}

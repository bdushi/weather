package al.bruno.weather.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.execSQL

/** Adds the exact place to the saved searches. Those saved before keep only their name. */
internal val AddPlaceToSearches = Migration(1, 2) { connection ->
    connection.execSQL("ALTER TABLE `CacheSearchEntity` ADD COLUMN `region` TEXT NOT NULL DEFAULT ''")
    connection.execSQL("ALTER TABLE `CacheSearchEntity` ADD COLUMN `lat` REAL")
    connection.execSQL("ALTER TABLE `CacheSearchEntity` ADD COLUMN `lon` REAL")
    connection.execSQL("DROP INDEX IF EXISTS `index_CacheSearchEntity_query`")
    connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_CacheSearchEntity_query_region` ON `CacheSearchEntity` (`query`, `region`)")
}

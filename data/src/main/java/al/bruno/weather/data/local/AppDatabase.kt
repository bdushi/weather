package al.bruno.weather.data.local

import al.bruno.weather.data.local.dao.SearchDao
import androidx.room3.Database
import androidx.room3.RoomDatabase
import al.bruno.weather.data.local.model.CacheSearchEntity

@Database(
    entities = [CacheSearchEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchDao(): SearchDao
}
package al.bruno.weather.data.local.dao

import al.bruno.weather.data.local.model.CacheSearchEntity
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchDao {
    @Insert(entity = CacheSearchEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCacheSearch(cacheSearchEntity: CacheSearchEntity): Long
    @Delete
    suspend fun deleteCacheSearch(cacheSearchEntity: CacheSearchEntity): Int
    @Query("SELECT * FROM CacheSearchEntity")
    fun getCacheSearch(): Flow<List<CacheSearchEntity>>
}
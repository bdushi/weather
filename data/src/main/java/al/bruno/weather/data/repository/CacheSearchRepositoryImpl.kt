package al.bruno.weather.data.repository

import al.bruno.domain.weather.model.CacheSearch
import al.bruno.domain.weather.model.Coordinates
import al.bruno.domain.weather.repository.CacheSearchRepository
import al.bruno.weather.data.local.CacheSearchLocalDataSource
import al.bruno.weather.data.local.model.CacheSearchEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [CacheSearchRepository::class])
class CacheSearchRepositoryImpl(
    private val cacheSearchLocalDataSource: CacheSearchLocalDataSource
) : CacheSearchRepository {
    override suspend fun insertCacheSearch(cacheSearch: CacheSearch): Long =
        cacheSearchLocalDataSource.insertCacheSearch(cacheSearch.toEntity())

    override suspend fun deleteCacheSearch(cacheSearch: CacheSearch): Int =
        cacheSearchLocalDataSource.deleteCacheSearch(cacheSearch.toEntity())

    override fun getCacheSearch(): Flow<List<CacheSearch>> =
        cacheSearchLocalDataSource.getCacheSearch().map { searches -> searches.map { it.toCacheSearch() } }

    private fun CacheSearch.toEntity() =
        CacheSearchEntity(id = id, query = query, region = region, lat = coordinates?.lat, lon = coordinates?.lon)

    private fun CacheSearchEntity.toCacheSearch(): CacheSearch {
        val coordinates = if (lat != null && lon != null) Coordinates(lon = lon, lat = lat) else null
        return CacheSearch(id = id, query = query, region = region, coordinates = coordinates)
    }
}

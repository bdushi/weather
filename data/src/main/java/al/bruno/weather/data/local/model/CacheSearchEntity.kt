package al.bruno.weather.data.local.model

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * A saved search.
 *
 * @property region Not null, as the unique index would treat every null as different.
 */
@Entity(
    indices = [Index(value = ["query", "region"], unique = true)]
)
data class CacheSearchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val query: String,
    @ColumnInfo(defaultValue = "")
    val region: String = "",
    val lat: Double? = null,
    val lon: Double? = null,
)

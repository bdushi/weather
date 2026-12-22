package al.bruno.weather.data.local.model

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    indices = [Index(value = ["query"], unique = true)]
)
data class CacheSearchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val query: String
)
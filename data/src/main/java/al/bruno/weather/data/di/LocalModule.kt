package al.bruno.weather.data.di

import al.bruno.weather.data.local.AddPlaceToSearches
import al.bruno.weather.data.local.AppDatabase
import al.bruno.weather.data.local.dao.SearchDao
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan
@Configuration
class LocalModule {
    @Single(createdAtStart = false)
    fun appDatabase(context: Context): AppDatabase {
        return Room.databaseBuilder<AppDatabase>(
            context,
            "weather"
        )
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(AddPlaceToSearches)
            .build()
    }

    @Single(createdAtStart = false)
    fun engagementDao(database: AppDatabase): SearchDao {
        return database.searchDao()
    }

    @Single(createdAtStart = false)
    fun settingsDataStore(context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }
}

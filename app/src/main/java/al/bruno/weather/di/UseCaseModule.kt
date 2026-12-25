package al.bruno.weather.di

import al.bruno.domain.weather.location.LocationProvider
import al.bruno.domain.weather.repository.CacheSearchRepository
import al.bruno.domain.weather.repository.CitySuggestionRepository
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.domain.weather.repository.WeatherRepository
import al.bruno.domain.weather.usecase.DeleteCacheSearchUseCase
import al.bruno.domain.weather.usecase.DetectCityUseCase
import al.bruno.domain.weather.usecase.GetCacheSearchUseCase
import al.bruno.domain.weather.usecase.GetCitySuggestionsUseCase
import al.bruno.domain.weather.usecase.GetDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetLargeTemperatureUseCase
import al.bruno.domain.weather.usecase.IsOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.ObserveDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetCityNameUseCase
import al.bruno.domain.weather.usecase.GetWeatherUseCase
import al.bruno.domain.weather.usecase.ObserveWeatherModelUseCase
import al.bruno.domain.weather.usecase.SetWeatherModelUseCase
import al.bruno.domain.weather.usecase.InsertCacheSearchUseCase
import al.bruno.domain.weather.usecase.SetDefaultCityUseCase
import al.bruno.domain.weather.usecase.SetLargeTemperatureUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("al.bruno.weather")
@Configuration
class UseCaseModule {
    @Single(createdAtStart = false)
    fun getWeatherUseCaseModule(weatherRepository: WeatherRepository) =
        GetWeatherUseCase(weatherRepository)

    @Single(createdAtStart = false)
    fun getCityNameUseCaseModule(weatherRepository: WeatherRepository) =
        GetCityNameUseCase(weatherRepository)

    @Single(createdAtStart = false)
    fun observeWeatherModelUseCaseModule(settingsRepository: SettingsRepository) =
        ObserveWeatherModelUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun setWeatherModelUseCaseModule(settingsRepository: SettingsRepository) =
        SetWeatherModelUseCase(settingsRepository)


    @Single(createdAtStart = false)
    fun deleteCacheSearchUseCaseModule(cacheSearchRepository: CacheSearchRepository) =
        DeleteCacheSearchUseCase(cacheSearchRepository)


    @Single(createdAtStart = false)
    fun getCacheSearchUseCaseModule(cacheSearchRepository: CacheSearchRepository) =
        GetCacheSearchUseCase(cacheSearchRepository)


    @Single(createdAtStart = false)
    fun insertCacheSearchUseCaseModule(cacheSearchRepository: CacheSearchRepository) =
        InsertCacheSearchUseCase(cacheSearchRepository)

    @Single(createdAtStart = false)
    fun getCitySuggestionsUseCaseModule(citySuggestionRepository: CitySuggestionRepository) =
        GetCitySuggestionsUseCase(citySuggestionRepository)

    @Single(createdAtStart = false)
    fun getLargeTemperatureUseCaseModule(settingsRepository: SettingsRepository) =
        GetLargeTemperatureUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun setLargeTemperatureUseCaseModule(settingsRepository: SettingsRepository) =
        SetLargeTemperatureUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun isOnboardingDoneUseCaseModule(settingsRepository: SettingsRepository) =
        IsOnboardingDoneUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun setOnboardingDoneUseCaseModule(settingsRepository: SettingsRepository) =
        SetOnboardingDoneUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun getDefaultCityUseCaseModule(settingsRepository: SettingsRepository) =
        GetDefaultCityUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun observeDefaultCityUseCaseModule(settingsRepository: SettingsRepository) =
        ObserveDefaultCityUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun setDefaultCityUseCaseModule(settingsRepository: SettingsRepository) =
        SetDefaultCityUseCase(settingsRepository)

    @Single(createdAtStart = false)
    fun detectCityUseCaseModule(locationProvider: LocationProvider, weatherRepository: WeatherRepository) =
        DetectCityUseCase(locationProvider, weatherRepository)
}
package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.model.CityWeather
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.repository.WeatherRepository

class GetWeatherUseCase(private val weatherRepository: WeatherRepository) {
    suspend operator fun invoke(query: Map<String, String>): Result<CityWeather> =
        weatherRepository.weather(query)
}

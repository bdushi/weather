package al.bruno.weather.data.network

import al.bruno.weather.data.network.model.PlaceResponse

/** The city with the name `q`, or the one at `lat` and `lon`. */
interface PlaceNetworkDataSource {
    suspend fun place(query: Map<String, String>): PlaceResponse
}

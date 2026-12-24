package al.bruno.domain.weather.model

/**
 * What came back from a request.
 *
 * - [Error.isNotFound]: What was asked for doesn't exist, e.g. an unknown city.
 */
sealed class Result<out R> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(
        val error: String? = "General Error",
        val isNotFound: Boolean = false,
    ) : Result<Nothing>()

    override fun toString(): String {
        return when (this) {
            is Success<*> -> "Success[data=$data]"
            is Error -> "Error[exception=$error]"
        }
    }
}
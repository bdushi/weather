package al.bruno.weather.data.di

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout

/** Waits [timeoutMillis] for an answer, and tries once more: now and then a request is never answered. */
internal fun HttpClientConfig<*>.giveUpSoon(timeoutMillis: Long) {
    install(HttpRequestRetry) {
        retryOnException(maxRetries = 1, retryOnTimeout = true)
        constantDelay(millis = 100, randomizationMs = 100)
    }
    install(HttpTimeout) { requestTimeoutMillis = timeoutMillis }
}

package to.kuudere.anisuge.platform

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

expect fun createHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient
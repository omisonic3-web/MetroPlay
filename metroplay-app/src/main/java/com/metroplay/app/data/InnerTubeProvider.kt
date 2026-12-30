package com.metroplay.app.data

import com.metrolist.innertubex.InnerTube
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Owns the HTTP transport and InnerTubeX client for the application process.
 * Authenticated sessions and credentials will be added only through explicit
 * user sign-in flows; never log cookies, tokens, signed URLs, or stream models.
 */
class InnerTubeProvider : AutoCloseable {
    private val httpClient = HttpClient(OkHttp)
    val client: InnerTube = InnerTube(httpClient = httpClient)

    override fun close() {
        client.close()
        httpClient.close()
    }
}

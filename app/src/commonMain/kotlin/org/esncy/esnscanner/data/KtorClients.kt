package org.esncy.esnscanner.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.submitForm
import io.ktor.http.Parameters
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.esncy.esnscanner.models.TokenViewModel

expect val engine: HttpClientEngineFactory<*>

class KtorClients(
    tokenViewModel: TokenViewModel
) {
    val publicClient = HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    val privateClient = HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val accessToken = tokenViewModel.dataFlow.value?.access
                    val refreshToken = tokenViewModel.dataFlow.value?.refresh
                    if (!accessToken.isNullOrEmpty() && !refreshToken.isNullOrEmpty()) {
                        BearerTokens(accessToken, refreshToken)
                    } else {
                        null
                    }
                }

                refreshTokens {
                    try {
                        if (tokenViewModel.settings?.localSectionDomain.isNullOrEmpty()) {
                            return@refreshTokens null
                        }

                        val response = client.submitForm(
                            url = "https://${tokenViewModel.settings!!.localSectionDomain}/oauth/token",
                            formParameters = Parameters.build {
                                append("grant_type", "refresh_token")
                                append("refresh_token", oldTokens?.refreshToken ?: "")
                                append("client_id", "4f6d6e69-6120-5363-616e-6e6572204170")
                            }
                        ) { markAsRefreshTokenRequest() }

                        if (response.status.value == 400 || response.status.value == 401) {
                            tokenViewModel.logout()
                            return@refreshTokens null
                        }

                        val responseBody: TokenResponse = response.body()

                        val payload = tokenViewModel.decodePayload(responseBody.accessToken)
                        if (payload != null) {
                            tokenViewModel.updateTokens(
                                responseBody.accessToken,
                                responseBody.refreshToken,
                                payload.permissions.toSet(),
                                payload.name
                            )
                        } else {
                            tokenViewModel.updateTokens(
                                responseBody.accessToken,
                                responseBody.refreshToken
                            )
                        }
                        BearerTokens(responseBody.accessToken, responseBody.refreshToken)
                    } catch (e: Exception) {
                        throw e
                    }
                }
            }
        }
    }
}
package com.ridepulse.app.data.repository

import com.ridepulse.app.data.local.CachedRouteDao
import com.ridepulse.app.data.local.toCachedEntity
import com.ridepulse.app.data.local.toRoute
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.data.network.ApiService
import com.ridepulse.app.data.network.safeApiCall

/** Wraps a route list result with a flag telling the UI whether it came from the network or the offline cache. */
data class RoutesResult(val routes: List<Route>, val fromCache: Boolean)

class RoutesRepository(
    private val api: ApiService,
    private val cacheDao: CachedRouteDao
) {
    /**
     * Fetches routes from the live REST API and refreshes the local cache
     * on success. On failure (no signal — the "tourist goes offline"
     * scenario from the brief), falls back to the last cached snapshot so
     * navigation keeps working; only returns a hard error if there's
     * nothing cached either.
     */
    suspend fun searchRoutes(
        query: String? = null,
        accessibleOnly: Boolean = false,
        ecoOnly: Boolean = false,
        maxPrice: Double? = null
    ): Result<RoutesResult> {
        val networkResult = safeApiCall {
            api.getRoutes(
                query = query?.takeIf { it.isNotBlank() },
                accessible = if (accessibleOnly) 1 else null,
                eco = if (ecoOnly) 1 else null,
                maxPrice = maxPrice
            )
        }

        return networkResult.fold(
            onSuccess = { body ->
                cacheDao.upsertAll(body.routes.map { it.toCachedEntity() })
                Result.success(RoutesResult(body.routes, fromCache = false))
            },
            onFailure = { error ->
                val cached = cacheDao.getAllOnce().map { it.toRoute() }
                if (cached.isNotEmpty()) {
                    Result.success(RoutesResult(cached, fromCache = true))
                } else {
                    Result.failure(error)
                }
            }
        )
    }

    suspend fun getRoute(id: String): Result<Route> =
        safeApiCall { api.getRoute(id) }.map { it.route }
}

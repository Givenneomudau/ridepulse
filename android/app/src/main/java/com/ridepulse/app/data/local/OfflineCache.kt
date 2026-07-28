package com.ridepulse.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ridepulse.app.data.model.Route
import kotlinx.coroutines.flow.Flow

/**
 * Caches route + stop data locally so a tourist who bought a day pass can
 * keep navigating with GTFS-style schedule data even if they lose signal
 * (the "offline mode" feature from the design brief). Live GPS naturally
 * cannot be shown offline, only the last-known cached snapshot.
 */
@Entity(tableName = "cached_routes")
data class CachedRouteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String?,
    val accessible: Int,
    val price: Double,
    val ecoFriendly: Int,
    val stopsJson: String,
    val cachedAtMillis: Long
)

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun stopsToJson(stops: List<com.ridepulse.app.data.model.Stop>): String = gson.toJson(stops)

    @TypeConverter
    fun jsonToStops(json: String): List<com.ridepulse.app.data.model.Stop> {
        val type = object : TypeToken<List<com.ridepulse.app.data.model.Stop>>() {}.type
        return gson.fromJson(json, type)
    }
}

@Dao
interface CachedRouteDao {
    @Upsert
    suspend fun upsertAll(routes: List<CachedRouteEntity>)

    @Query("SELECT * FROM cached_routes ORDER BY name ASC")
    fun observeAll(): Flow<List<CachedRouteEntity>>

    @Query("SELECT * FROM cached_routes ORDER BY name ASC")
    suspend fun getAllOnce(): List<CachedRouteEntity>

    @Query("SELECT * FROM cached_routes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedRouteEntity?

    @Query("DELETE FROM cached_routes")
    suspend fun clear()
}

@Database(entities = [CachedRouteEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class RidePulseDatabase : RoomDatabase() {
    abstract fun cachedRouteDao(): CachedRouteDao

    companion object {
        @Volatile private var INSTANCE: RidePulseDatabase? = null

        fun getInstance(context: Context): RidePulseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RidePulseDatabase::class.java,
                    "ridepulse.db"
                ).build().also { INSTANCE = it }
            }
    }
}

fun Route.toCachedEntity(): CachedRouteEntity = CachedRouteEntity(
    id = id,
    name = name,
    shortName = shortName,
    accessible = accessible,
    price = price,
    ecoFriendly = ecoFriendly,
    stopsJson = Gson().toJson(stops),
    cachedAtMillis = System.currentTimeMillis()
)

fun CachedRouteEntity.toRoute(): Route {
    val type = object : TypeToken<List<com.ridepulse.app.data.model.Stop>>() {}.type
    val stops: List<com.ridepulse.app.data.model.Stop> = Gson().fromJson(stopsJson, type)
    return Route(
        id = id,
        name = name,
        shortName = shortName,
        accessible = accessible,
        price = price,
        ecoFriendly = ecoFriendly,
        stops = stops
    )
}

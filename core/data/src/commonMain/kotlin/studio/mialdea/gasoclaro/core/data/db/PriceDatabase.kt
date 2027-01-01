package studio.mialdea.gasoclaro.core.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.coroutines.CoroutineContext

@Database(entities = [ConsultationEntity::class, StationEntity::class], version = 1)
@ConstructedBy(PriceDatabaseConstructor::class)
abstract class PriceDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
}

// Room writes the `actual` of every platform.
@Suppress("KotlinNoActualForExpect")
expect object PriceDatabaseConstructor : RoomDatabaseConstructor<PriceDatabase> {
    override fun initialize(): PriceDatabase
}

/**
 * Setup shared by every platform.
 *
 * Only for data that can be downloaded again, so a schema change drops it instead of migrating it.
 * Anything the user creates must be stored somewhere else.
 */
fun RoomDatabase.Builder<PriceDatabase>.buildPriceDatabase(queryContext: CoroutineContext): PriceDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(queryContext)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

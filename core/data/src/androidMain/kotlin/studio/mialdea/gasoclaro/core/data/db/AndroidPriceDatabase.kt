package studio.mialdea.gasoclaro.core.data.db

import android.content.Context
import androidx.room3.Room
import kotlinx.coroutines.Dispatchers

fun androidPriceDatabase(context: Context): PriceDatabase = Room.databaseBuilder<PriceDatabase>(
    context = context.applicationContext,
    name = context.getDatabasePath("prices.db").absolutePath,
    factory = { PriceDatabaseConstructor.initialize() },
).buildPriceDatabase(Dispatchers.IO)

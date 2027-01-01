package studio.mialdea.gasoclaro.core.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

/** One good answer of the official source for a province. Its stations live and die with it. */
@Entity(tableName = "consultation")
data class ConsultationEntity(
    @PrimaryKey @ColumnInfo(name = "province_id") val provinceId: String,
    @ColumnInfo(name = "consulted_at") val consultedAtMillis: Long,
)

/** Prices are columns, not rows of another table: they are always read and replaced together. */
@Entity(
    tableName = "station",
    foreignKeys = [
        ForeignKey(
            entity = ConsultationEntity::class,
            parentColumns = ["province_id"],
            childColumns = ["province_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("province_id")],
)
data class StationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "province_id") val provinceId: String,
    val brand: String,
    val address: String,
    val town: String,
    val latitude: Double,
    val longitude: Double,
    /** Thousandths of a euro. Null when the station does not sell the fuel. */
    val diesel: Int?,
    @ColumnInfo(name = "gasoline_95") val gasoline95: Int?,
    @ColumnInfo(name = "gasoline_98") val gasoline98: Int?,
    val lpg: Int?,
)

data class ConsultationWithStations(
    @Embedded val consultation: ConsultationEntity,
    @Relation(parentColumns = ["province_id"], entityColumns = ["province_id"])
    val stations: List<StationEntity>,
)

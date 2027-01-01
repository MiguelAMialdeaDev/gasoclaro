package studio.mialdea.gasoclaro.core.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {
    /** In a transaction, so prices are never paired with the time of another consultation. */
    @Transaction
    @Query("SELECT * FROM consultation WHERE province_id = :provinceId")
    fun observe(provinceId: String): Flow<ConsultationWithStations?>

    /** All or nothing: if it fails or the app dies halfway, the previous prices stay. */
    @Transaction
    suspend fun replace(consultation: ConsultationEntity, stations: List<StationEntity>) {
        deleteConsultation(consultation.provinceId)
        insertConsultation(consultation)
        upsertStations(stations)
    }

    @Query("DELETE FROM consultation WHERE province_id = :provinceId")
    suspend fun deleteConsultation(provinceId: String)

    @Insert
    suspend fun insertConsultation(consultation: ConsultationEntity)

    /** Upsert, not insert: a station repeated in the official list must not lose the whole refresh. */
    @Upsert
    suspend fun upsertStations(stations: List<StationEntity>)
}

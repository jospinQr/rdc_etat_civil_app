package org.megamind.rdc_etat_civil_app.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.data.local.entity.EtablissementSanteEntity

@Dao
interface EtablissementSanteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEtablissement(etablissement: EtablissementSanteEntity)

    @Query("SELECT * FROM etablissements_sante WHERE id = :id")
    suspend fun getEtablissementById(id: Long): EtablissementSanteEntity?

    @Query("SELECT * FROM etablissements_sante ORDER BY nom ASC")
    fun getAllEtablissements(): Flow<List<EtablissementSanteEntity>>

    @Query("DELETE FROM etablissements_sante WHERE id = :id")
    suspend fun deleteEtablissementById(id: Long)

    @Query("UPDATE etablissements_sante SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, isSynced: Boolean)

    @Query("SELECT * FROM etablissements_sante WHERE isSynced = 0")
    suspend fun getUnsyncedEtablissements(): List<EtablissementSanteEntity>
}

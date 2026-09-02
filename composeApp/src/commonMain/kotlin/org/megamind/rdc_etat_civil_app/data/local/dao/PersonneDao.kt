package org.megamind.rdc_etat_civil_app.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import org.megamind.rdc_etat_civil_app.data.local.entity.PersonneEntity

@Dao
interface PersonneDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonne(personne: PersonneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonnes(personnes: List<PersonneEntity>)

    @Query("SELECT * FROM personnes WHERE id = :id")
    suspend fun getPersonneById(id: Long): PersonneEntity?

    // --- Paging ---

    @Query("SELECT * FROM personnes ORDER BY nom ASC, postnom ASC")
    fun getAllPersonnesPaging(): PagingSource<Int, PersonneEntity>

    @Query("""
        SELECT * FROM personnes 
        WHERE nom LIKE '%' || :query || '%' 
        OR postnom LIKE '%' || :query || '%' 
        OR prenom LIKE '%' || :query || '%'
        ORDER BY nom ASC, postnom ASC
    """)
    fun searchPersonnesByNamePaging(query: String): PagingSource<Int, PersonneEntity>

    // --- Delete ---

    @Query("DELETE FROM personnes WHERE id = :id")
    suspend fun deletePersonneById(id: Long)

    // --- Sync Support ---

    @Query("UPDATE personnes SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, isSynced: Boolean)

    @Query("SELECT * FROM personnes WHERE isSynced = 0")
    suspend fun getUnsyncedPersonnes(): List<PersonneEntity>
}
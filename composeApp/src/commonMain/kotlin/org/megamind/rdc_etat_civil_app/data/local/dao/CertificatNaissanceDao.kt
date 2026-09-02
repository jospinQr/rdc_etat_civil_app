package org.megamind.rdc_etat_civil_app.data.local.dao


import androidx.paging.PagingSource
import androidx.room.*
import java.time.LocalDate
import org.megamind.rdc_etat_civil_app.data.local.entity.*

@Dao
interface CertificatNaissanceDao {

    // --- Create / Update ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificat(certificat: CertificatNaissanceEntity)

    // --- Read ---

    @Transaction
    @Query("SELECT * FROM certificats_naissance WHERE id = :id")
    suspend fun getCertificatById(id: Long): CertificatNaissanceWithDetails?

    @Transaction
    @Query("SELECT * FROM certificats_naissance ORDER BY dateDelivrance DESC")
    fun getAllCertificatsPaging(): PagingSource<Int, CertificatNaissanceWithDetails>

    // --- Search ---

    /**
     * Recherche textuelle simple sur les noms de l'enfant ou des parents
     */
    @Transaction
    @Query("""
        SELECT cn.* FROM certificats_naissance cn
        INNER JOIN personnes p_enfant ON cn.enfantId = p_enfant.id
        WHERE p_enfant.nom LIKE '%' || :query || '%' OR p_enfant.postnom LIKE '%' || :query || '%'
        ORDER BY cn.dateDelivrance DESC
    """)
    fun searchCertificatsPaging(query: String): PagingSource<Int, CertificatNaissanceWithDetails>

    /**
     * Recherche avancée par filtres
     */
    @Transaction
    @Query("""
        SELECT * FROM certificats_naissance 
        WHERE (:etablissementId IS NULL OR etablissementSanteId = :etablissementId)
        AND (:dateDebut IS NULL OR dateDelivrance >= :dateDebut)
        AND (:dateFin IS NULL OR dateDelivrance <= :dateFin)
        AND (:naissanceDomicile IS NULL OR naissanceDomicile = :naissanceDomicile)
        ORDER BY dateDelivrance DESC
    """)
    fun searchCertificatsAdvancedPaging(
        etablissementId: Long?,
        dateDebut: LocalDate?,
        dateFin: LocalDate?,
        naissanceDomicile: Boolean?
    ): PagingSource<Int, CertificatNaissanceWithDetails>

    // --- Delete ---

    @Query("DELETE FROM certificats_naissance WHERE id = :id")
    suspend fun deleteCertificatById(id: Long)

    // --- Sync Support ---

    @Query("UPDATE certificats_naissance SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, isSynced: Boolean)

    @Transaction
    @Query("SELECT * FROM certificats_naissance WHERE isSynced = 0")
    suspend fun getUnsyncedCertificats(): List<CertificatNaissanceWithDetails>
}

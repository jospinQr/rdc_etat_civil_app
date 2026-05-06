package org.megamind.rdc_etat_civil_app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.data.local.entity.CommuneEntite
import org.megamind.rdc_etat_civil_app.data.local.entity.EntiteEntity
import org.megamind.rdc_etat_civil_app.data.local.entity.ProvinceEntity

@Dao
interface TerritoireDao {


    //Province
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProvinces(province: List<ProvinceEntity>)

    @Query("SELECT * FROM provinces WHERE id=:id ")
    fun getProvinceById(id: Long): Flow<ProvinceEntity?>
    @Query("SELECT COUNT(*) FROM provinces")
    suspend fun countProvinces(): Int


    //entite
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveEntite(entites: List<EntiteEntity>)

    @Query("SELECT * FROM entites WHERE id=:id ")
    fun getEntiteById(id: Long): Flow<EntiteEntity?>
    @Query("SELECT COUNT(*) FROM entites")
    suspend fun countEntites(): Int


    //commune
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCommune(entites: List<CommuneEntite>)

    @Query("SELECT * FROM communes WHERE id=:id ")
    fun getCommuneByid(id: Long): Flow<CommuneEntite?>
    @Query("SELECT COUNT(*) FROM communes")
    suspend fun countCommunes(): Int

}

package org.megamind.rdc_etat_civil_app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.data.local.entity.ProvinceEntity

@Dao
interface ProvinceDao {



    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun save(province: List<ProvinceEntity>)

    @Query("SELECT * FROM provinces WHERE id=:id ")
    fun getById(id: Long): Flow<ProvinceEntity>

}
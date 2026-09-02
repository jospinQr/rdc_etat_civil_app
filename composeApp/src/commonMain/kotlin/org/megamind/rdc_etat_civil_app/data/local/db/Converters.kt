package org.megamind.rdc_etat_civil_app.data.local.db

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.SituationMatrimoniale
import org.megamind.rdc_etat_civil_app.domain.model.StatutPersonne
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement

class Converters {
    private val dateDefformatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.format(dateDefformatter)

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it, dateDefformatter) }

    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? = value?.format(timeFormatter)

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it, timeFormatter) }

    @TypeConverter
    fun fromSexe(value: Sexe): String = value.name

    @TypeConverter
    fun toSexe(value: String): Sexe = Sexe.valueOf(value)

    @TypeConverter
    fun fromStatutPersonne(value: StatutPersonne): String = value.name

    @TypeConverter
    fun toStatutPersonne(value: String): StatutPersonne = StatutPersonne.valueOf(value)

    @TypeConverter
    fun fromSituationMatrimoniale(value: SituationMatrimoniale): String = value.name

    @TypeConverter
    fun toSituationMatrimoniale(value: String): SituationMatrimoniale = SituationMatrimoniale.valueOf(value)

    @TypeConverter
    fun fromTypeEtablissement(value: TypeEtablissement): String = value.name

    @TypeConverter
    fun toTypeEtablissement(value: String): TypeEtablissement = TypeEtablissement.valueOf(value)
}

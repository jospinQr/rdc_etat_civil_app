package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.megamind.rdc_etat_civil_app.domain.model.Sexe

/**
 * Composants de formulaire, pensés pour la souris comme pour le doigt (tablette) :
 * cibles d'au moins 48 dp, champs date et heure qui s'ouvrent d'un appui n'importe où,
 * clavier adapté à chaque saisie (majuscules pour les noms, pavé numérique…).
 */

@Composable
fun TwoColumnFields(
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        if (maxWidth >= FormTwoColumnMinWidth) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FormColumnGap)
            ) {
                Box(modifier = Modifier.weight(1f)) { first() }
                Box(modifier = Modifier.weight(1f)) { second() }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(FormFieldGap)
            ) {
                first()
                second()
            }
        }
    }
}

@Composable
fun SingleField(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.widthIn(max = FormFieldMaxWidth)) {
            content()
        }
    }
}

@Composable
fun AppFormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    readOnly: Boolean = false,
    trailingContent: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    /** Majuscules automatiques du clavier virtuel (noms en capitales, prénoms…). */
    capitalisation: KeyboardCapitalization = KeyboardCapitalization.None,
    /** Action de la touche du clavier (Rechercher, Entrée sur ordinateur) ; null : comportement par défaut. */
    onImeAction: (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier
            .widthIn(max = FormFieldMaxWidth)
            .fillMaxWidth(),
        placeholder = {
            if (placeholder.isNotBlank()) {
                Text(placeholder)
            }
        },
        shape = MaterialTheme.shapes.medium,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
            capitalization = capitalisation,
        ),
        keyboardActions = onImeAction?.let { action -> KeyboardActions(onAny = { action() }) } ?: KeyboardActions.Default,
        readOnly = readOnly,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        trailingIcon = trailingContent,
    )
}

/**
 * Champ en lecture seule qui ouvre un sélecteur (date, heure) d'un appui n'importe où sur le champ,
 * à la souris, au doigt ou au clavier (Entrée, Espace).
 */
@Composable
private fun ChampSelecteur(
    valeurAffichee: String,
    label: String,
    placeholder: String,
    icone: ImageVector,
    actionAccessible: String,
    error: String?,
    onOuvrir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.widthIn(max = FormFieldMaxWidth).fillMaxWidth()) {
        OutlinedTextField(
            value = valeurAffichee,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { Icon(icone, contentDescription = null) },
            isError = error != null,
            supportingText = error?.let { message -> { Text(message) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        // Surface d'appui au-dessus du champ (hors message d'erreur), le champ en lecture seule ne réagissant pas au clic
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(56.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button, onClickLabel = actionAccessible, onClick = onOuvrir)
        )
    }
}

/**
 * Date au format ISO (AAAA-MM-JJ) dans le formulaire, affichée JJ/MM/AAAA.
 * Le calendrier permet aussi la saisie au clavier (icône crayon), plus rapide sur ordinateur.
 *
 * @param datesFuturesAutorisees faux pour une date de naissance ou de délivrance : les jours à venir sont grisés.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppDatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    datesFuturesAutorisees: Boolean = false,
) {
    var showPicker by remember { mutableStateOf(false) }

    ChampSelecteur(
        valeurAffichee = value.dateAffichee(),
        label = label,
        placeholder = "JJ/MM/AAAA",
        icone = Icons.Rounded.CalendarMonth,
        actionAccessible = "Choisir la date",
        error = error,
        onOuvrir = { showPicker = true },
        modifier = modifier,
    )

    if (showPicker) {
        val aujourdhui = LocalDate.now()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = value.toEpochMillisOrNull(),
            yearRange = 1900..(aujourdhui.year + if (datesFuturesAutorisees) 1 else 0),
            selectableDates = if (datesFuturesAutorisees) {
                object : SelectableDates {}
            } else {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) =
                        utcTimeMillis <= aujourdhui.toEpochDay() * MILLIS_PER_DAY
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.toLocalDateString()?.let(onValueChange)
                        showPicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Heure (HH:MM) choisie sur un cadran, adapté au doigt ; l'icône clavier bascule vers la saisie
 * des chiffres, plus rapide à la souris et au clavier.
 */
@Composable
fun AppTimePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var showPicker by remember { mutableStateOf(false) }

    ChampSelecteur(
        valeurAffichee = value,
        label = label,
        placeholder = "HH:MM",
        icone = Icons.Rounded.Schedule,
        actionAccessible = "Choisir l'heure",
        error = error,
        onOuvrir = { showPicker = true },
        modifier = modifier,
    )

    if (showPicker) {
        SelecteurHeureDialog(
            initialValue = value,
            onDismiss = { showPicker = false },
            onConfirm = {
                onValueChange(it)
                showPicker = false
            }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SelecteurHeureDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parties = initialValue.split(":")
    val etat = rememberTimePickerState(
        initialHour = parties.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0,
        initialMinute = parties.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0,
        is24Hour = true,
    )
    var saisieClavier by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Heure de naissance") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                if (saisieClavier) TimeInput(state = etat) else TimePicker(state = etat)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm("${etat.hour.twoDigits()}:${etat.minute.twoDigits()}") }) {
                Text("Valider")
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { saisieClavier = !saisieClavier }) {
                    Icon(
                        if (saisieClavier) Icons.Rounded.Schedule else Icons.Rounded.Keyboard,
                        contentDescription = if (saisieClavier) "Choisir sur le cadran" else "Saisir au clavier",
                    )
                }
                TextButton(onClick = onDismiss) { Text("Annuler") }
            }
        }
    )
}

/** Sexe choisi par deux grands boutons côte à côte : une seule touche, au doigt comme à la souris. */
@Composable
fun SexeRadioSelector(
    sexe: Sexe,
    onSexeChange: (Sexe) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(Sexe.MASCULIN to "Masculin", Sexe.FEMININ to "Féminin")
    Column(
        modifier = modifier
            .widthIn(max = FormFieldMaxWidth)
            .fillMaxWidth()
    ) {
        Text(
            text = "Sexe",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (valeur, libelle) ->
                SegmentedButton(
                    selected = sexe == valeur,
                    onClick = { onSexeChange(valeur) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(libelle)
                }
            }
        }
    }
}

@Composable
fun FormSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

private val FormatAffichage: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/** « 2026-11-10 » → « 10/11/2026 » ; une valeur non reconnue est affichée telle quelle. */
internal fun String.dateAffichee(): String =
    runCatching { LocalDate.parse(this).format(FormatAffichage) }.getOrDefault(this)

private fun String.toEpochMillisOrNull(): Long? {
    return runCatching { LocalDate.parse(this).toEpochDay() * MILLIS_PER_DAY }.getOrNull()
}

private fun Long.toLocalDateString(): String {
    return LocalDate.ofEpochDay(this / MILLIS_PER_DAY).toString()
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')

/** Largeur maximale d'un champ : au-delà, une saisie courte devient difficile à suivre du regard. */
private val FormFieldMaxWidth = 560.dp
private val FormFieldGap = 8.dp
private val FormColumnGap = 16.dp
private val FormTwoColumnMinWidth = 520.dp
private const val MILLIS_PER_DAY = 86_400_000L

package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.megamind.rdc_etat_civil_app.domain.model.Sexe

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
                horizontalArrangement = Arrangement.spacedBy(FormFieldGap)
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
@OptIn(ExperimentalMaterial3Api::class)
fun AppDatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = value.toEpochMillisOrNull()
    )

    Box(modifier = modifier.widthIn(max = FormFieldMaxWidth)) {
        AppFormTextField(
            value = value,
            onValueChange = {},
            label = label,
            placeholder = "AAAA-MM-JJ",
            error = error,
            readOnly = true,
            trailingContent = {
                TextButton(onClick = { showPicker = true }) {
                    Text("Choisir")
                }
            }
        )
    }

    if (showPicker) {
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.toLocalDateString()?.let(onValueChange)
                        showPicker = false
                    }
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

@Composable
fun AppTimePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var showPicker by remember { mutableStateOf(false) }

    AppFormTextField(
        value = value,
        onValueChange = {},
        label = label,
        modifier = modifier,
        placeholder = "HH:MM",
        error = error,
        readOnly = true,
        trailingContent = {
            TextButton(onClick = { showPicker = true }) {
                Text("Choisir")
            }
        }
    )

    if (showPicker) {
        TimePickerDialog(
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
private fun TimePickerDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialParts = initialValue.split(":")
    var selectedHour by remember {
        mutableStateOf(initialParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0)
    }
    var selectedMinute by remember {
        mutableStateOf(initialParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choisir l'heure") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NumberPickerMenu(
                    label = "Heure",
                    value = selectedHour,
                    range = 0..23,
                    modifier = Modifier.weight(1f),
                    onValueChange = { selectedHour = it }
                )
                NumberPickerMenu(
                    label = "Minute",
                    value = selectedMinute,
                    range = 0..59,
                    modifier = Modifier.weight(1f),
                    onValueChange = { selectedMinute = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm("${selectedHour.twoDigits()}:${selectedMinute.twoDigits()}")
                }
            ) {
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
private fun NumberPickerMenu(
    label: String,
    value: Int,
    range: IntRange,
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Button(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$label: ${value.twoDigits()}")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            range.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.twoDigits()) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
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
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        readOnly = readOnly,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        trailingIcon = trailingContent,

    )
}

@Composable
fun SexeRadioSelector(
    sexe: Sexe,
    onSexeChange: (Sexe) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .widthIn(max = FormFieldMaxWidth)
            .fillMaxWidth()
    ) {
        Text(
            text = "Sexe",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioOption(
                selected = sexe == Sexe.MASCULIN,
                label = "Masculin",
                onClick = { onSexeChange(Sexe.MASCULIN) }
            )
            RadioOption(
                selected = sexe == Sexe.FEMININ,
                label = "Feminin",
                onClick = { onSexeChange(Sexe.FEMININ) }
            )
        }
    }
}

@Composable
private fun RadioOption(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        TextButton(onClick = onClick) {
            Text(label)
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

private fun String.toEpochMillisOrNull(): Long? {
    return runCatching { LocalDate.parse(this).toEpochDay() * MILLIS_PER_DAY }.getOrNull()
}

private fun Long.toLocalDateString(): String {
    return LocalDate.ofEpochDay(this / MILLIS_PER_DAY).toString()
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')

private val FormFieldMaxWidth = 280.dp
private val FormFieldGap = 8.dp
private val FormTwoColumnMinWidth = 600.dp
private const val MILLIS_PER_DAY = 86_400_000L

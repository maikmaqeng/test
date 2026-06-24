package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(newValue)
        },
        label = { Text(label) },
        placeholder = { Text("DD.MM.AA") },
        trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Selecionar data",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        singleLine = true,
        modifier = modifier
    )

    if (showDatePicker) {
        val initialSelectedDate = remember(value) {
            parseDateString(value)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelectedDate
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val formatter = SimpleDateFormat("dd.MM.yy", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val formattedDate = formatter.format(Date(selectedMillis))
                            onValueChange(formattedDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

fun getCurrentDateFormatted(): String {
    val formatter = SimpleDateFormat("dd.MM.yy", Locale.getDefault())
    return formatter.format(Date())
}

fun convertToDdMmYy(dateStr: String?): String {
    if (dateStr.isNullOrBlank()) return getCurrentDateFormatted()
    val formats = listOf("dd.MM.yy", "dd/MM/yy", "dd.MM.yyyy", "dd/MM/yyyy", "yyyy-MM-dd")
    for (format in formats) {
        try {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            val date = sdf.parse(dateStr.trim())
            if (date != null) {
                return SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(date)
            }
        } catch (e: Exception) {
            // Continue
        }
    }
    return dateStr
}

private fun parseDateString(dateStr: String): Long? {
    if (dateStr.isBlank()) return null
    val formats = listOf("dd.MM.yy", "dd/MM/yy", "dd.MM.yyyy", "dd/MM/yyyy", "yyyy-MM-dd")
    for (format in formats) {
        try {
            val sdf = SimpleDateFormat(format, Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = sdf.parse(dateStr.trim())
            if (date != null) {
                return date.time
            }
        } catch (e: Exception) {
            // Continue
        }
    }
    return null
}

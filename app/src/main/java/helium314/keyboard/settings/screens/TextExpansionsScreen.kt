// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.TextExpansionStore
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.initPreview
import helium314.keyboard.latin.utils.previewDark

@Composable
fun TextExpansionsScreen(onClickBack: () -> Unit) {
    val context = LocalContext.current
    var entries by remember { mutableStateOf(TextExpansionStore.getAll(context)) }
    var showEditor by remember { mutableStateOf(false) }
    var editingTrigger by remember { mutableStateOf<String?>(null) }
    var trigger by remember { mutableStateOf("") }
    var replacement by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun refresh() { entries = TextExpansionStore.getAll(context) }
    fun openEditor(entry: TextExpansionStore.Entry? = null) {
        editingTrigger = entry?.trigger
        trigger = entry?.trigger ?: ""
        replacement = entry?.replacement ?: ""
        errorMessage = null
        showEditor = true
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(TextExpansionStore.exportJson(context))
                } ?: errorMessage("Unable to open destination")
            }.onFailure { errorMessage = it.message ?: "Export failed" }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: errorMessage("Unable to open selected file")
                TextExpansionStore.importJson(context, json, false)
                refresh()
            }.onFailure { errorMessage = it.message ?: "Import failed" }
        }
    }

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "Text expansions",
        settings = emptyList()
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Exact, case-sensitive triggers expand when you finish the token with a separator. Expansions stay on this device.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { openEditor() }) { Text("Add expansion") }
                TextButton(onClick = { exportLauncher.launch("heliboard-text-expansions.json") }) { Text("Export") }
                TextButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) }) { Text("Import") }
            }
            if (entries.isEmpty()) {
                Text("No expansions yet.")
            } else {
                entries.forEach { entry ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(entry.trigger)
                            Row {
                                TextButton(onClick = { openEditor(entry) }) { Text("Edit") }
                                TextButton(onClick = {
                                    TextExpansionStore.remove(context, entry.trigger)
                                    refresh()
                                }) { Text("Delete") }
                            }
                        }
                        Text(entry.replacement)
                    }
                }
            }
            errorMessage?.let { Text(it) }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingTrigger == null) "Add expansion" else "Edit expansion") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trigger,
                        onValueChange = { trigger = it; errorMessage = null },
                        label = { Text("Trigger (one token)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = replacement,
                        onValueChange = { replacement = it; errorMessage = null },
                        label = { Text("Replacement text") },
                        minLines = 2
                    )
                    errorMessage?.let { Text(it) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        val cleanTrigger = trigger.trim()
                        if (editingTrigger != null && editingTrigger != cleanTrigger)
                            TextExpansionStore.remove(context, editingTrigger!!)
                        TextExpansionStore.put(context, cleanTrigger, replacement)
                        refresh()
                        showEditor = false
                    }.onFailure { errorMessage = it.message ?: "Invalid expansion" }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview
@Composable
private fun PreviewTextExpansions() {
    initPreview(LocalContext.current)
    Theme(previewDark) { Surface { TextExpansionsScreen { } } }
}

// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.R
import helium314.keyboard.latin.dictionary.SharedUserDictionaryAccess
import helium314.keyboard.latin.common.splitOnWhitespace
import helium314.keyboard.latin.utils.SubtypeLocaleUtils
import helium314.keyboard.latin.utils.SubtypeSettings.getEnabledSubtypes
import helium314.keyboard.latin.utils.SubtypeSettings.getSystemLocales
import helium314.keyboard.latin.utils.getSecondaryLocales
import helium314.keyboard.latin.utils.locale
import helium314.keyboard.latin.utils.NextScreenIcon
import helium314.keyboard.settings.SearchScreen
import helium314.keyboard.settings.SettingsDestination
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.settings.initPreview
import helium314.keyboard.latin.utils.previewDark
import java.util.Locale
import java.util.TreeSet

@Composable
fun PersonalDictionariesScreen(
    onClickBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val locales: MutableList<Locale?> = getSortedDictionaryLocales().toMutableList()
    locales.add(0, null)
    var consent by remember { mutableStateOf(SharedUserDictionaryAccess.getConsentState(ctx)) }
    var pendingChoice by remember { mutableStateOf<SharedUserDictionaryAccess.ConsentState?>(null) }
    var importStatus by remember { mutableStateOf<String?>(null) }
    SearchScreen(
        onClickBack = onClickBack,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.edit_personal_dictionary))
                when (consent) {
                    SharedUserDictionaryAccess.ConsentState.UNSET -> {
                        Text(stringResource(R.string.shared_user_dictionary_setup_instruction))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = pendingChoice == SharedUserDictionaryAccess.ConsentState.ENABLED,
                                onClick = { pendingChoice = SharedUserDictionaryAccess.ConsentState.ENABLED })
                            Text(stringResource(R.string.shared_user_dictionary_allow))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = pendingChoice == SharedUserDictionaryAccess.ConsentState.DISABLED,
                                onClick = { pendingChoice = SharedUserDictionaryAccess.ConsentState.DISABLED })
                            Text(stringResource(R.string.shared_user_dictionary_disable))
                        }
                        Button(enabled = pendingChoice != null, onClick = {
                            pendingChoice?.let {
                                SharedUserDictionaryAccess.setConsentState(ctx, it)
                                consent = it
                                pendingChoice = null
                            }
                        }) { Text(stringResource(R.string.shared_user_dictionary_save_choice)) }
                        Text(stringResource(R.string.shared_user_dictionary_unset_import_note))
                        Button(onClick = {
                            importStatus = try {
                                ctx.getString(R.string.shared_user_dictionary_imported_count,
                                    SharedUserDictionaryAccess.importProviderEntries(ctx))
                            } catch (error: Exception) {
                                ctx.getString(R.string.shared_user_dictionary_import_failed,
                                    error.message ?: "unknown error")
                            }
                        }) { Text(stringResource(R.string.shared_user_dictionary_import)) }
                    }
                    SharedUserDictionaryAccess.ConsentState.ENABLED -> {
                        Text(stringResource(R.string.shared_user_dictionary_enabled))
                        TextButton(onClick = { consent = SharedUserDictionaryAccess.ConsentState.UNSET }) { Text(stringResource(R.string.shared_user_dictionary_change_choice)) }
                    }
                    SharedUserDictionaryAccess.ConsentState.DISABLED -> {
                        Text(stringResource(R.string.shared_user_dictionary_disabled))
                        Button(onClick = {
                            importStatus = try {
                                ctx.getString(R.string.shared_user_dictionary_imported_count,
                                    SharedUserDictionaryAccess.importProviderEntries(ctx))
                            } catch (error: Exception) {
                                ctx.getString(R.string.shared_user_dictionary_import_failed,
                                    error.message ?: "unknown error")
                            }
                        }) { Text(stringResource(R.string.shared_user_dictionary_import)) }
                        TextButton(onClick = { consent = SharedUserDictionaryAccess.ConsentState.UNSET }) { Text(stringResource(R.string.shared_user_dictionary_change_choice)) }
                    }
                }
                importStatus?.let { Text(it) }
            }
        },
        filteredItems = { term ->
            if (consent != SharedUserDictionaryAccess.ConsentState.ENABLED) emptyList()
            else locales.filter { locale ->
                locale.getLocaleDisplayNameForUserDictSettings(ctx).replace("(", "")
                    .splitOnWhitespace().any { it.startsWith(term, true) }
            }
        },
        itemContent = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        SettingsDestination.navigateTo(SettingsDestination.PersonalDictionary + (it?.toLanguageTag() ?: ""))
                    }
                    .heightIn(min = 44.dp)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(it.getLocaleDisplayNameForUserDictSettings(ctx), style = MaterialTheme.typography.bodyLarge)
                NextScreenIcon()
            }
        }
    )
}

fun getSortedDictionaryLocales(): TreeSet<Locale> {
    val sortedLocales = sortedSetOf<Locale>(compareBy { it.toLanguageTag().lowercase() })

    // Add the main language selected in the "Language and Layouts" setting except "No language"
    for (mainSubtype in getEnabledSubtypes(true)) {
        val mainLocale = mainSubtype.locale()
        if (mainLocale.toLanguageTag() != SubtypeLocaleUtils.NO_LANGUAGE) {
            sortedLocales.add(mainLocale)
        }
        // Secondary language is added only if main language is selected
        val enabled = getEnabledSubtypes(false)
        for (subtype in enabled) {
            if (subtype.locale() == mainLocale) sortedLocales.addAll(getSecondaryLocales(subtype.extraValue))
        }
    }

    sortedLocales.addAll(getSystemLocales())
    return sortedLocales
}

@Preview
@Composable
private fun Preview() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        Surface {
            PersonalDictionariesScreen { }
        }
    }
}

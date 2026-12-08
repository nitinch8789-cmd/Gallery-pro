/*
 * SPDX-FileCopyrightText: 2023 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.edit
import com.dot.gallery.core.dataStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.dot.gallery.R
import com.dot.gallery.feature_node.presentation.settings.components.SettingsAppHeader
import com.dot.gallery.feature_node.presentation.settings.components.SettingsItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navigateUp: () -> Unit,
    navigate: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    val settingsList = viewModel.rememberSettingsList(navigate)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            val result = runCatching {
                val prefs = context.dataStore.data.first().asMap()
                val json = JSONObject()
                prefs.forEach { (key, value) ->
                    val type = when (value) {
                        is Boolean -> "boolean"
                        is Int -> "int"
                        is Long -> "long"
                        is Float -> "float"
                        is Double -> "double"
                        is Set<*> -> "stringSet"
                        else -> "string"
                    }
                    val encodedValue = if (value is Set<*>) JSONArray(value.filterIsInstance<String>()) else value
                    json.put(key.name, JSONObject().put("type", type).put("value", encodedValue))
                }
                val output = checkNotNull(context.contentResolver.openOutputStream(uri, "wt")) {
                    "Unable to open the selected file"
                }
                output.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write(json.toString(2))
                    writer.flush()
                }
            }
            result.onSuccess {
                Toast.makeText(context, "Settings exported successfully", Toast.LENGTH_LONG).show()
            }.onFailure { error ->
                Toast.makeText(context, "Export failed: ${error.localizedMessage ?: "Unknown error"}", Toast.LENGTH_LONG).show()
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            runCatching {
                val jsonText = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read settings file")
                val json = JSONObject(jsonText)
                context.dataStore.edit { prefs ->
                    prefs.clear()
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val name = keys.next()
                        val entry = json.getJSONObject(name)
                        val value = entry.get("value")
                        when (entry.getString("type")) {
                            "boolean" -> prefs[booleanPreferencesKey(name)] = value as Boolean
                            "int" -> prefs[intPreferencesKey(name)] = (value as Number).toInt()
                            "long" -> prefs[longPreferencesKey(name)] = (value as Number).toLong()
                            "float" -> prefs[floatPreferencesKey(name)] = (value as Number).toFloat()
                            "double" -> prefs[doublePreferencesKey(name)] = (value as Number).toDouble()
                            "string" -> prefs[stringPreferencesKey(name)] = value as String
                            "stringSet" -> {
                                val array = value as JSONArray
                                prefs[stringSetPreferencesKey(name)] =
                                    (0 until array.length()).map { array.getString(it) }.toSet()
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color(0xFF09080D),
                    scrolledContainerColor = Color(0xFF111019)
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = padding
        ) {
            item { SettingsAppHeader() }
            items(
                items = settingsList,
                key = { it.title + it.type.toString() }
            ) { SettingsItem(it) }
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp)) {
                    Text(text = "Backup & Restore", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Export your Gallery Pro settings to a JSON file or restore them later.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { exportLauncher.launch("GalleryPro-settings.json") }, modifier = Modifier.weight(1f)) {
                            Text("Export")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) }, modifier = Modifier.weight(1f)) {
                            Text("Import")
                        }
                    }
                }
            }
        }
    }

}
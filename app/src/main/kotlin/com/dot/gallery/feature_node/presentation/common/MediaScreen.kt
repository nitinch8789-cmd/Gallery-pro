/*
 * SPDX-FileCopyrightText: 2023 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.common

import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.dot.gallery.R
import com.dot.gallery.core.Constants.Animation.enterAnimation
import com.dot.gallery.core.Constants.Animation.exitAnimation
import com.dot.gallery.core.Constants.PERMISSIONS
import com.dot.gallery.core.Constants.Target.TARGET_TRASH
import com.dot.gallery.core.MediaState
import com.dot.gallery.core.presentation.components.Error
import com.dot.gallery.core.presentation.components.LoadingMedia
import com.dot.gallery.core.presentation.components.MediaTypeFilterButton
import com.dot.gallery.core.presentation.components.NavigationActions
import com.dot.gallery.core.presentation.components.NavigationButton
import com.dot.gallery.core.presentation.components.SelectionSheet
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaItem
import com.dot.gallery.feature_node.domain.use_case.MediaHandleUseCase
import com.dot.gallery.feature_node.presentation.common.components.MediaGridView
import com.dot.gallery.feature_node.presentation.common.components.TwoLinedDateToolbarTitle
import com.dot.gallery.feature_node.presentation.search.MainSearchBar
import com.dot.gallery.feature_node.presentation.util.Screen
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.flow.StateFlow

@OptIn(
    ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class
)
@Composable
fun MediaScreen(
    paddingValues: PaddingValues,
    albumId: Long = -1L,
    target: String? = null,
    albumName: String,
    retrieveMedia: (() -> Unit)? = null,
    handler: MediaHandleUseCase,
    mediaState: StateFlow<MediaState>,
    selectionState: MutableState<Boolean>,
    selectedMedia: SnapshotStateList<Media>,
    toggleSelection: (Int) -> Unit,
    allowHeaders: Boolean = true,
    showMonthlyHeader: Boolean = false,
    enableStickyHeaders: Boolean = true,
    allowNavBar: Boolean = false,
    navActionsContent: @Composable (RowScope.(expandedDropDown: MutableState<Boolean>, result: ActivityResultLauncher<IntentSenderRequest>) -> Unit),
    emptyContent: @Composable () -> Unit,
    aboveGridContent: @Composable (() -> Unit)? = null,
    onMediaFilter: (String?) -> Unit = {},
    mediaViewModel: MediaViewModel = hiltViewModel(),
    navigate: (route: String) -> Unit,
    navigateUp: () -> Unit,
    toggleNavbar: (Boolean) -> Unit,
    isScrolling: MutableState<Boolean> = remember { mutableStateOf(false) },
    searchBarActive: MutableState<Boolean> = mutableStateOf(false),
    onActivityResult: (result: ActivityResult) -> Unit,
) {

    /** STRING BLOCK **/
    val requestPermission = stringResource(R.string.request_permissions)
    /** ************ **/

    /** Permission Handling BLOCK **/
    val mediaPermissions =
        rememberMultiplePermissionsState(PERMISSIONS) { retrieveMedia?.invoke() }
    LaunchedEffect(Unit) {
        if (!mediaPermissions.allPermissionsGranted) {
            mediaPermissions.launchMultiplePermissionRequest()
        }
    }
    /** Trigger retrieveMedia after permission is granted */
    if (!mediaPermissions.allPermissionsGranted) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = mediaPermissions::launchMultiplePermissionRequest) {
                Text(text = requestPermission)
            }
        }
    }
    /** ************ **/
    else {
        val showSearchBar = albumId == -1L && target == null
        val scrollBehavior =
            TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

        /** STATES BLOCK **/
        val state by mediaState.collectAsStateWithLifecycle()
        var folderSearchQuery by rememberSaveable(albumId) { mutableStateOf("") }
        var folderSearchVisible by rememberSaveable(albumId) { mutableStateOf(false) }
        val folderSearchActive = albumId != -1L && target == null
        val displayedState = remember(state, folderSearchQuery) {
            if (folderSearchQuery.isBlank()) state else {
                val query = folderSearchQuery.trim()
                val filteredMedia = state.media.filter {
                    it.label.contains(query, ignoreCase = true) ||
                        it.path.contains(query, ignoreCase = true)
                }
                val filteredIds = filteredMedia.map { it.id }.toSet()
                fun filterItems(items: List<MediaItem>): List<MediaItem> =
                    items.mapNotNull { item ->
                        when (item) {
                            is MediaItem.Header -> {
                                val matching = item.data.filter { it.id in filteredIds }
                                if (matching.isEmpty()) null else item.copy(data = matching)
                            }
                            is MediaItem.MediaViewItem ->
                                if (item.media.id in filteredIds) item else null
                        }
                    }
                state.copy(
                    media = filteredMedia,
                    mappedMedia = filterItems(state.mappedMedia),
                    mappedMediaWithMonthly = filterItems(state.mappedMediaWithMonthly)
                )
            }
        }
        /** ************ **/

        /** Selection state handling **/
        fun clearSelection() {
            selectionState.value = false
            selectedMedia.clear()
        }

        LaunchedEffect(LocalConfiguration.current, selectionState.value) {
            if (allowNavBar) {
                toggleNavbar(!selectionState.value)
            }
        }
        /** ************  **/

        Box {
            Scaffold(
                modifier = Modifier
                    .then(
                        if (!showSearchBar)
                            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        else Modifier
                    ),
                topBar = {
                    if (!showSearchBar) {
                        LargeTopAppBar(
                            title = {
                                TwoLinedDateToolbarTitle(
                                    albumName = albumName,
                                    dateHeader = if (folderSearchActive) "" else state.dateHeader
                                )
                            },
                            navigationIcon = {
                                NavigationButton(
                                    albumId = albumId,
                                    target = target,
                                    navigateUp = navigateUp,
                                    clearSelection = { clearSelection() },
                                    selectionState = selectionState,
                                    alwaysGoBack = true,
                                )
                            },
                            actions = {
                                if (folderSearchActive) {
                                    IconButton(onClick = {
                                        folderSearchVisible = !folderSearchVisible
                                        if (!folderSearchVisible) folderSearchQuery = ""
                                    }) {
                                        Icon(
                                            imageVector = if (folderSearchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                                            contentDescription = if (folderSearchVisible) "Close folder search" else "Search in folder"
                                        )
                                    }
                                }
                                NavigationActions(
                                    actions = navActionsContent,
                                    onActivityResult = onActivityResult
                                )
                            },
                            scrollBehavior = scrollBehavior
                        )
                    } else {
                        MainSearchBar(
                            bottomPadding = paddingValues.calculateBottomPadding(),
                            navigate = navigate,
                            toggleNavbar = toggleNavbar,
                            selectionState = selectionState,
                            isScrolling = isScrolling,
                            activeState = searchBarActive
                        ) {
                            NavigationActions(
                                actions = navActionsContent,
                                onActivityResult = onActivityResult
                            )
                        }
                    }
                }
            ) { it ->
                AnimatedVisibility(
                    visible = state.isLoading,
                    enter = enterAnimation,
                    exit = exitAnimation
                ) {
                    LoadingMedia(
                        paddingValues = PaddingValues(
                            top = it.calculateTopPadding(),
                            bottom = paddingValues.calculateBottomPadding() + 16.dp + 64.dp
                        )
                    )
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    if (folderSearchActive && folderSearchVisible) {
                        OutlinedTextField(
                            value = folderSearchQuery,
                            onValueChange = { folderSearchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            singleLine = true,
                            placeholder = { Text("Search in this folder") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Search, contentDescription = "Search")
                            },
                            trailingIcon = {
                                if (folderSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { folderSearchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            }
                        )
                    }
                    if (target == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
                        ) {
                            MediaTypeFilterButton(onFilter = mediaViewModel::applyMediaFilter)
                        }
                    }
                    MediaGridView(
                    mediaState = displayedState,
                    allowSelection = true,
                    showSearchBar = showSearchBar,
                    searchBarPaddingTop = paddingValues.calculateTopPadding(),
                    enableStickyHeaders = enableStickyHeaders,
                    paddingValues = PaddingValues(
                        top = it.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding() + 16.dp + 64.dp
                    ),
                    selectionState = selectionState,
                    selectedMedia = selectedMedia,
                    allowHeaders = allowHeaders && !folderSearchActive,
                    showMonthlyHeader = showMonthlyHeader && !folderSearchActive,
                    toggleSelection = toggleSelection,
                    aboveGridContent = aboveGridContent,
                    isScrolling = isScrolling
                    ) {
                        val albumRoute = "albumId=$albumId"
                        val targetRoute = "target=$target"
                        val param =
                            if (target != null) targetRoute else albumRoute
                        navigate(Screen.MediaViewScreen.route + "?mediaId=${it.id}&$param")
                    }
                }
                /** Error State Handling Block **/
                if (state.error.isNotEmpty())
                    Error(errorMessage = state.error)
                else if (!displayedState.isLoading && displayedState.media.isEmpty())
                    emptyContent.invoke()
                /** ************ **/
            }
            if (target != TARGET_TRASH) {
                SelectionSheet(
                    modifier = Modifier
                        .align(Alignment.BottomEnd),
                    selectedMedia = selectedMedia,
                    target = target,
                    selectionState = selectionState,
                    handler = handler
                )
            }
        }
    }
}
/*
 * SPDX-FileCopyrightText: 2023 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.albums

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.Settings.Album.rememberAlbumSize
import com.dot.gallery.core.Settings.Album.rememberAlbumGridHorizontalSpacing
import com.dot.gallery.core.Settings.Album.rememberAlbumGridVerticalSpacing
import com.dot.gallery.core.Settings.Album.rememberLastSort
import com.dot.gallery.core.presentation.components.EmptyMedia
import com.dot.gallery.core.presentation.components.Error
import com.dot.gallery.core.presentation.components.FilterButton
import com.dot.gallery.core.presentation.components.MediaTypeFilterButton
import com.dot.gallery.feature_node.presentation.albums.components.AlbumComponent
import com.dot.gallery.feature_node.presentation.albums.components.CarouselPinnedAlbums
import com.dot.gallery.feature_node.presentation.search.MainSearchBar
import com.dot.gallery.feature_node.presentation.util.Screen

@Composable
fun AlbumsScreen(
    navigate: (route: String) -> Unit,
    toggleNavbar: (Boolean) -> Unit,
    paddingValues: PaddingValues,
    viewModel: AlbumsViewModel = hiltViewModel(),
    isScrolling: MutableState<Boolean>,
    searchBarActive: MutableState<Boolean>
) {
    val state by viewModel.albumsState.collectAsStateWithLifecycle()
    val pinnedState by viewModel.pinnedAlbumState.collectAsStateWithLifecycle()
    val filterOptions = viewModel.rememberFilters()
    val albumSortSetting by rememberLastSort()
    val albumSize by rememberAlbumSize()
    val albumGridHorizontalSpacing by rememberAlbumGridHorizontalSpacing()
    val albumGridVerticalSpacing by rememberAlbumGridVerticalSpacing()
    val safeHorizontalSpacing = albumGridHorizontalSpacing.coerceAtLeast(0f)
    val safeVerticalSpacing = albumGridVerticalSpacing.coerceAtLeast(0f)
    val gridState = rememberLazyGridState()

    LaunchedEffect(albumSortSetting) {
        val filterOption = filterOptions.first { it.selected }
        filterOption.onClick(filterOption.mediaOrder)
    }
    LaunchedEffect(gridState.isScrollInProgress) {
        isScrolling.value = gridState.isScrollInProgress
    }

    Scaffold(
        topBar = {
            if (searchBarActive.value) {
                MainSearchBar(
                    bottomPadding = paddingValues.calculateBottomPadding(),
                    navigate = navigate,
                    toggleNavbar = { toggleNavbar(false) },
                    isScrolling = isScrolling,
                    activeState = searchBarActive
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                color = Color(0xD9161320),
                                shape = RoundedCornerShape(30.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0x55D0BCFF),
                                shape = RoundedCornerShape(30.dp)
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { searchBarActive.value = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.searchbar_title),
                                tint = Color(0xFFD0BCFF)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "Gallery",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFF7F2FF),
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp
                            )
                            Text(
                                text = "PRO",
                                modifier = Modifier
                                    .padding(start = 7.dp)
                                    .background(
                                        color = Color(0xFF2A203B),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                color = Color(0xFFD0BCFF),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        IconButton(onClick = { navigate(Screen.SettingsScreen.route) }) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.settings_title),
                                tint = Color(0xFFD0BCFF)
                            )
                        }
                    }
                }
            }
        }
    ) {
        LazyVerticalGrid(
            state = gridState,
            modifier = Modifier
                .padding(horizontal = safeHorizontalSpacing.dp)
                .fillMaxSize(),
            columns = GridCells.Adaptive(Dp(albumSize)),
            contentPadding = PaddingValues(
                top = it.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding() + 16.dp + 64.dp
            ),
            verticalArrangement = Arrangement.spacedBy(safeVerticalSpacing.dp),
            horizontalArrangement = Arrangement.spacedBy(safeHorizontalSpacing.dp)
        ) {
            if (pinnedState.albums.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Text(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .padding(bottom = 24.dp),
                            text = stringResource(R.string.pinned_albums_title),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        CarouselPinnedAlbums(
                            albumList = pinnedState.albums,
                            onAlbumClick = viewModel.onAlbumClick(navigate),
                            onAlbumLongClick = viewModel.onAlbumLongClick
                        )
                    }
                }
            }
            if (state.albums.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaTypeFilterButton(onFilter = viewModel::applyMediaFilter)
                        Box(modifier = Modifier.weight(1f)) {
                            FilterButton(filterOptions = filterOptions.toTypedArray())
                        }
                    }
                }
            }
            items(
                items = state.albums,
                key = { item -> item.toString() }
            ) { item ->
                AlbumComponent(
                    album = item,
                    onItemClick = viewModel.onAlbumClick(navigate),
                    onTogglePinClick = viewModel.onAlbumLongClick,
                    horizontalSpacing = albumGridHorizontalSpacing
                )
            }
        }
        /** Error State Handling Block **/
        if (state.error.isNotEmpty()) {
            Error(errorMessage = state.error)
        } else if (state.albums.isEmpty() && pinnedState.albums.isEmpty()) {
            EmptyMedia(modifier = Modifier.fillMaxSize())
        }
        /** ************ **/
    }
}
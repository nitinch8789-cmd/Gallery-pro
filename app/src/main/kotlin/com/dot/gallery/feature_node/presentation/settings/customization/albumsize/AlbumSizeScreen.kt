/*
 * SPDX-FileCopyrightText: 2023 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dot.gallery.feature_node.presentation.settings.customization.albumsize

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dot.gallery.R
import com.dot.gallery.core.Settings.Album.rememberAlbumSize
import com.dot.gallery.core.Settings.Album.rememberAlbumCardRadius
import com.dot.gallery.core.Settings.Album.rememberAlbumImageRadius
import com.dot.gallery.core.Settings.Album.rememberAlbumGridHorizontalSpacing
import com.dot.gallery.core.Settings.Album.rememberAlbumGridVerticalSpacing
import com.dot.gallery.core.Settings.Album.rememberAlbumCardPadding
import com.dot.gallery.core.Settings.Album.rememberAlbumTitleSize
import com.dot.gallery.core.Settings.Album.rememberAlbumImageRatio
import com.dot.gallery.core.Settings.Album.rememberAlbumCardBottomPadding
import com.dot.gallery.core.presentation.components.DragHandle
import com.dot.gallery.core.presentation.components.util.AutoResizeText
import com.dot.gallery.core.presentation.components.util.FontSizeRange
import com.dot.gallery.feature_node.domain.model.Album
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumSizeScreen(
    navigateUp: () -> Unit
) {
    val fakeAlbums = remember {
        listOf(
            Album(id = 1, label = "Camera", pathToThumbnail = "", timestamp = 10, count = 14),
            Album(id = 2, label = "Screenshots", pathToThumbnail = "", timestamp = 9, count = 27),
            Album(id = 3, label = "Pictures", pathToThumbnail = "", timestamp = 8, count = 10),
            Album(id = 4, label = "My Album", pathToThumbnail = "", timestamp = 8, count = 104)
        )
    }
    val bottomSheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = bottomSheetState)
    var albumSize by rememberAlbumSize()
    var cardRadius by rememberAlbumCardRadius()
    var imageRadius by rememberAlbumImageRadius()
    var gridHorizontalSpacing by rememberAlbumGridHorizontalSpacing()
    var gridVerticalSpacing by rememberAlbumGridVerticalSpacing()
    var cardPadding by rememberAlbumCardPadding()
    var titleSize by rememberAlbumTitleSize()
    var imageRatio by rememberAlbumImageRatio()
    var bottomPadding by rememberAlbumCardBottomPadding()
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        sheetContentColor = MaterialTheme.colorScheme.onSurface,
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetPeekHeight = 64.dp,
        sheetDragHandle = { DragHandle() },
        sheetContent = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 48.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = stringResource(R.string.change_album_size), style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = {
                            albumSize = 178f; cardRadius = 22f; imageRadius = 16f
                            gridHorizontalSpacing = 8f; gridVerticalSpacing = 8f; cardPadding = 8f; titleSize = 13f
                            imageRatio = 1f; bottomPadding = 0f
                        },
                        border = null,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) { Text(text = stringResource(R.string.reset)) }
                }
                CustomizationSlider("Album tile width", albumSize, "${albumSize.roundToInt()} dp", 60f..300f) { albumSize = it.roundToInt().toFloat() }
                CustomizationSlider("Card corner radius", cardRadius, "${cardRadius.roundToInt()} dp", 8f..36f) { cardRadius = it.roundToInt().toFloat() }
                CustomizationSlider("Thumbnail corner radius", imageRadius, "${imageRadius.roundToInt()} dp", 4f..32f) { imageRadius = it.roundToInt().toFloat() }
                CustomizationSlider("Grid width spacing", gridHorizontalSpacing, "${gridHorizontalSpacing.roundToInt()} dp", -32f..32f) { gridHorizontalSpacing = it.roundToInt().toFloat() }
                CustomizationSlider("Grid height spacing", gridVerticalSpacing, "${gridVerticalSpacing.roundToInt()} dp", 0f..32f) { gridVerticalSpacing = it.roundToInt().toFloat() }
                CustomizationSlider("Card inner spacing", cardPadding, "${cardPadding.roundToInt()} dp", 0f..16f) { cardPadding = it.roundToInt().toFloat() }
                CustomizationSlider("Card bottom height", bottomPadding, "${bottomPadding.roundToInt()} dp", -32f..32f) { bottomPadding = it.roundToInt().toFloat() }
                CustomizationSlider("Album name size", titleSize, "${titleSize.roundToInt()} sp", 9f..20f) { titleSize = it.roundToInt().toFloat() }
                CustomizationSlider("Photo aspect ratio", imageRatio, "${(imageRatio * 100).roundToInt()}%", 0.65f..1.4f) { imageRatio = (it * 100).roundToInt() / 100f }
            }
        },
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.album_card_size)) },
                navigationIcon = {
                    IconButton(onClick = { navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(id = R.string.back_cd))
                    }
                }
            )
        },
        content = {
            val safeHorizontalSpacing = gridHorizontalSpacing.coerceAtLeast(0f)
            val safeVerticalSpacing = gridVerticalSpacing.coerceAtLeast(0f)
            LazyVerticalGrid(
                modifier = Modifier.padding(horizontal = safeHorizontalSpacing.dp).fillMaxSize(),
                columns = GridCells.Adaptive(Dp(albumSize)),
                contentPadding = PaddingValues(top = it.calculateTopPadding() + 16.dp, bottom = it.calculateBottomPadding() + 16.dp + 64.dp),
                verticalArrangement = Arrangement.spacedBy(safeVerticalSpacing.dp),
                horizontalArrangement = Arrangement.spacedBy(safeHorizontalSpacing.dp)
            ) {
                items(items = fakeAlbums, key = { item -> item.toString() }) { item ->
                    FakeAlbumComponent(album = item)
                }
            }
        }
    )
}

@Composable
private fun FakeAlbumComponent(album: Album) {
    val cardPadding by rememberAlbumCardPadding()
    val bottomPadding by rememberAlbumCardBottomPadding()
    val titleSize by rememberAlbumTitleSize()
    val bottomAdjustmentPx = with(LocalDensity.current) { bottomPadding.dp.roundToPx() }
    Column(
        modifier = Modifier.padding(horizontal = 8.dp).clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = cardPadding.dp, top = cardPadding.dp, end = cardPadding.dp, bottom = cardPadding.dp)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val adjustedHeight = (placeable.height + bottomAdjustmentPx).coerceAtLeast(0)
                layout(placeable.width, adjustedHeight) { placeable.place(0, 0) }
            },
    ) {
        FakeAlbumImage(album = album)
        AutoResizeText(
            modifier = Modifier.padding(top = 5.dp).padding(horizontal = 8.dp),
            text = album.label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            fontSizeRange = FontSizeRange(min = (titleSize - 2f).coerceAtLeast(8f).sp, max = titleSize.sp)
        )
    }
}

@Composable
private fun FakeAlbumImage(album: Album) {
    val albumSize by rememberAlbumSize()
    val imageRadius by rememberAlbumImageRadius()
    val imageRatio by rememberAlbumImageRatio()
    val imageId = when (album.id) {
        1L -> R.drawable.image_sample_1
        2L -> R.drawable.image_sample_2
        3L -> R.drawable.image_sample_3
        4L -> R.drawable.image_sample_4
        else -> R.drawable.image_sample_1
    }
    Image(
        modifier = Modifier.aspectRatio(imageRatio.coerceIn(0.65f, 1.4f)).size(Dp(albumSize))
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(imageRadius.dp))
            .clip(RoundedCornerShape(imageRadius.dp)),
        painter = painterResource(id = imageId),
        contentDescription = album.label,
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun CustomizationSlider(
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = valueLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

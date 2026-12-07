/*
 * SPDX-FileCopyrightText: 2023 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.data.data_types

import android.content.ContentResolver
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import com.dot.gallery.feature_node.data.data_source.Query
import com.dot.gallery.feature_node.domain.model.Album
import com.dot.gallery.feature_node.domain.util.MediaOrder
import com.dot.gallery.feature_node.domain.util.OrderType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun ContentResolver.getAlbums(query: Query = Query.AlbumQuery(), mediaOrder: MediaOrder = MediaOrder.Date(OrderType.Descending)): List<Album> {
    return withContext(Dispatchers.IO) {
        // Bucket ID lookup is O(1), avoiding repeated linear scans for every media row.
        val albumsById = LinkedHashMap<Long, Album>()
        val bundle = query.bundle ?: Bundle()
        val albumQuery = query.copy(
            bundle = bundle.apply {
                putInt(
                    ContentResolver.QUERY_ARG_SORT_DIRECTION,
                    ContentResolver.QUERY_SORT_DIRECTION_DESCENDING
                )
                putStringArray(
                    ContentResolver.QUERY_ARG_SORT_COLUMNS,
                    arrayOf(MediaStore.MediaColumns.DATE_MODIFIED)
                )
            },
        )
        with(query(albumQuery)) {
            moveToFirst()
            while (!isAfterLast) {
                try {
                    val id = getLong(getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID))
                    val label: String? = try {
                        getString(getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME))
                    } catch (e: Exception) {
                        Build.MODEL
                    }
                    val thumbnailPath =
                        getString(getColumnIndexOrThrow(MediaStore.Images.Media.DATA))
                    val thumbnailDate =
                        getLong(getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED))
                    val currentAlbum = albumsById[id]
                    if (currentAlbum == null) {
                        albumsById[id] = Album(
                            id, label ?: Build.MODEL, thumbnailPath, thumbnailDate, count = 1
                        )
                    } else {
                        currentAlbum.count++
                        if (currentAlbum.timestamp <= thumbnailDate) {
                            albumsById[id] = Album(
                                id,
                                label ?: Build.MODEL,
                                thumbnailPath,
                                thumbnailDate,
                                count = currentAlbum.count
                            )
                        }
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
                moveToNext()
            }
            close()
        }
        return@withContext mediaOrder.sortAlbums(albumsById.values.toList())
    }
}
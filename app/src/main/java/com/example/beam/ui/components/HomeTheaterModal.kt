package com.example.beam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.beam.data.model.FileItem
import com.example.beam.data.model.MediaMetadata
import com.example.beam.data.model.MovieMetadata
import com.example.beam.data.model.SubtitleItem
import com.example.beam.ui.theme.BeamFocusCyan
import com.example.beam.ui.theme.BeamFocusCyanBright
import com.example.beam.ui.theme.BeamGreen
import com.example.beam.ui.theme.BeamRose

@Composable
fun HomeTheaterModal(
    item: FileItem,
    tmdbMetadata: MovieMetadata?,
    mediaMetadata: MediaMetadata?,
    subtitlesList: List<SubtitleItem>,
    isFetchingSubtitles: Boolean,
    onDismiss: () -> Unit,
    onPlay: (FileItem) -> Unit,
    onDownloadSubtitle: (SubtitleItem, FileItem) -> Unit,
    onDelete: (FileItem) -> Unit,
    onShareQr: ((FileItem) -> Unit)? = null
) {
    var showSubtitlePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmationDialog(
            title = stringResource(R.string.confirm_delete_title),
            itemName = item.name,
            sizeFormatted = item.formattedSize,
            isDirectory = item.isDirectory,
            onConfirm = {
                showDeleteConfirm = false
                onDismiss()
                onDelete(item)
            },
            onDismiss = {
                showDeleteConfirm = false
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        val scrollState = rememberScrollState()
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, BeamFocusCyanBright, RoundedCornerShape(24.dp))
                .testTag("home_theater_modal"),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // Movie Backdrop Banner with Overlay & Poster
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0D111A))
                        .border(1.dp, BeamFocusCyanBright.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                ) {
                    // Backdrop Image
                    if (!tmdbMetadata?.backdropUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = tmdbMetadata?.backdropUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = item.file,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dark Gradient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.3f),
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )

                    // Hero Poster Card & Metadata Info Row inside Backdrop
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Poster Image
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1B2333))
                                .border(1.5.dp, BeamFocusCyanBright, RoundedCornerShape(12.dp))
                        ) {
                            if (!tmdbMetadata?.posterUrl.isNullOrEmpty()) {
                                AsyncImage(
                                    model = tmdbMetadata?.posterUrl,
                                    contentDescription = tmdbMetadata?.title ?: item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Movie,
                                        contentDescription = null,
                                        tint = BeamFocusCyanBright,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "4K MOVIE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BeamFocusCyanBright
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Movie Title & Badges
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            val titleText = tmdbMetadata?.title?.ifEmpty { item.name } ?: item.name
                            Text(
                                text = titleText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Rating & Year Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (tmdbMetadata != null && tmdbMetadata.rating > 0.0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFFFB300).copy(alpha = 0.25f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFFFC107),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = String.format(java.util.Locale.US, "%.1f", tmdbMetadata.rating),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFC107)
                                        )
                                    }
                                }

                                if (!tmdbMetadata?.releaseYear.isNullOrEmpty() && tmdbMetadata?.releaseYear != "N/A") {
                                    Text(
                                        text = tmdbMetadata?.releaseYear ?: "",
                                        fontSize = 12.sp,
                                        color = Color.LightGray,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (mediaMetadata?.hasResolution == true) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BeamFocusCyanBright.copy(alpha = 0.25f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = mediaMetadata.resolutionFormatted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BeamFocusCyanBright
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Plot Overview Section
                if (!tmdbMetadata?.overview.isNullOrEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Plot Synopsis",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BeamFocusCyanBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tmdbMetadata.overview,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp,
                            maxLines = 4
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Subtitle Selection Modal Expandable Row
                if (showSubtitlePicker) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, BeamFocusCyanBright, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Subtitle to Download",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = BeamFocusCyanBright
                            )
                            TvFocusableCard(
                                onClick = { showSubtitlePicker = false },
                                modifier = Modifier
                                    .padding(2.dp),
                                shape = RoundedCornerShape(6.dp),
                                defaultBgColor = Color.Transparent,
                                focusBorderColor = BeamRose
                            ) {
                                Text(
                                    text = "Close",
                                    fontSize = 12.sp,
                                    color = BeamRose,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isFetchingSubtitles) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = BeamFocusCyanBright)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Searching OpenSubtitles...", fontSize = 12.sp, color = Color.White)
                            }
                        } else {
                            subtitlesList.forEach { sub ->
                                TvFocusableCard(
                                    onClick = {
                                        showSubtitlePicker = false
                                        onDownloadSubtitle(sub, item)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    defaultBgColor = MaterialTheme.colorScheme.surface,
                                    focusBorderColor = BeamFocusCyanBright
                                ) { isFocused ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sub.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Language: ${sub.language} • Rating: ${sub.rating}/10",
                                                fontSize = 11.sp,
                                                color = Color.LightGray
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = "Download Subtitle",
                                            tint = BeamGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Play Movie Button
                    TvFocusableCard(
                        onClick = {
                            onPlay(item)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        defaultBgColor = BeamFocusCyanBright,
                        focusBorderColor = Color.White,
                        testTag = "home_theater_play_btn"
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Play Video",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    // Download Subtitles Button
                    TvFocusableCard(
                        onClick = { showSubtitlePicker = true },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        defaultBgColor = BeamGreen.copy(alpha = 0.2f),
                        focusBorderColor = BeamGreen,
                        testTag = "download_subtitles_btn"
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ClosedCaption,
                                contentDescription = null,
                                tint = BeamGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Subtitles",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BeamGreen
                            )
                        }
                    }

                    // Share QR
                    if (onShareQr != null) {
                        TvFocusableCard(
                            onClick = { onShareQr(item) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            defaultBgColor = BeamFocusCyan.copy(alpha = 0.15f),
                            focusBorderColor = BeamFocusCyanBright,
                            testTag = "home_theater_share_btn"
                        ) { isFocused ->
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = BeamFocusCyanBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Share QR",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BeamFocusCyanBright
                                )
                            }
                        }
                    }

                    // Delete
                    TvFocusableCard(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        defaultBgColor = BeamRose.copy(alpha = 0.15f),
                        focusBorderColor = BeamRose,
                        testTag = "home_theater_delete_btn"
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = BeamRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Delete",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BeamRose
                            )
                        }
                    }
                }
            }
        }
    }
}

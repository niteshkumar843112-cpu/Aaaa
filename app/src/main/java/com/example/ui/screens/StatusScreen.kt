package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.StatusStoryEntity
import com.example.localization.AppStrings

@Composable
fun StatusScreen(
    stories: List<StatusStoryEntity>,
    userName: String,
    strings: AppStrings,
    onAddStory: (caption: String, mediaUri: String?, bgColorHex: Long) -> Unit,
    onStoryViewed: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewingStory by remember { mutableStateOf<StatusStoryEntity?>(null) }
    var showAddTextDialog by remember { mutableStateOf(false) }

    val photoStoryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddStory(strings.addPhotoStatus, uri.toString(), 0xFF066744)
        }
    }

    val recentStories = stories.filter { !it.isViewed }
    val viewedStories = stories.filter { it.isViewed }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            // My Status Header Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAddTextDialog = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("my_status_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    AvatarCircle(
                        initials = userName.take(2),
                        colorHex = 0xFF066744,
                        size = 54.dp
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.myStatus,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.myStatus,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = strings.tapToAddStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { showAddTextDialog = true },
                    modifier = Modifier.testTag("add_text_status_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = strings.addTextStatus)
                }
                IconButton(
                    onClick = {
                        photoStoryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("add_photo_status_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = strings.addPhotoStatus)
                }
            }
        }

        if (recentStories.isNotEmpty()) {
            item {
                Text(
                    text = strings.recentUpdates,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(recentStories, key = { it.id }) { story ->
                StoryRow(
                    story = story,
                    ringColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        onStoryViewed(story.id)
                        viewingStory = story
                    }
                )
            }
        }

        if (viewedStories.isNotEmpty()) {
            item {
                Text(
                    text = strings.viewedUpdates,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(viewedStories, key = { it.id }) { story ->
                StoryRow(
                    story = story,
                    ringColor = MaterialTheme.colorScheme.outlineVariant,
                    onClick = { viewingStory = story }
                )
            }
        }
    }

    viewingStory?.let { story ->
        Dialog(
            onDismissRequest = { viewingStory = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(story.backgroundColorHex))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!story.mediaUri.isNullOrBlank()) {
                    AsyncImage(
                        model = story.mediaUri,
                        contentDescription = story.caption,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = story.authorName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = formatTimeShort(story.timestamp),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                IconButton(
                    onClick = { viewingStory = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = story.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
                    )
                }
            }
        }
    }

    if (showAddTextDialog) {
        var caption by remember { mutableStateOf("") }
        var selectedColor by remember { mutableLongStateOf(0xFF066744) }
        val palette = listOf(0xFF066744, 0xFFE67E22, 0xFF006A6A, 0xFF2E5A88, 0xFF6B2D5C)

        AlertDialog(
            onDismissRequest = { showAddTextDialog = false },
            title = { Text(strings.addTextStatus) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text(strings.statusPlaceholder) },
                        modifier = Modifier.fillMaxWidth().testTag("status_caption_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        palette.forEach { colorHex ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                                    .border(
                                        width = if (selectedColor == colorHex) 3.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = colorHex }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showAddTextDialog = false
                            photoStoryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.addPhotoStatus)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddStory(caption, null, selectedColor)
                        showAddTextDialog = false
                    },
                    enabled = caption.isNotBlank(),
                    modifier = Modifier.testTag("post_status_button")
                ) {
                    Text(strings.postStatus)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTextDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun StoryRow(
    story: StatusStoryEntity,
    ringColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("story_item_${story.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(2.5.dp, ringColor, CircleShape)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            AvatarCircle(
                initials = story.authorName.take(2),
                colorHex = story.avatarColorHex,
                size = 48.dp
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = story.authorName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${formatTimeShort(story.timestamp)} • ${story.caption}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

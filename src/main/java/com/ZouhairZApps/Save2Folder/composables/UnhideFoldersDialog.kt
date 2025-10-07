package com.ZouhairZApps.Save2Folder.composables

import android.net.Uri
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ZouhairZApps.Save2Folder.FolderScanner
import androidx.compose.material.*
import androidx.compose.ui.window.Dialog
import com.ZouhairZApps.Save2Folder.R
import com.ZouhairZApps.Save2Folder.composables.animations.contentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.dialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberContentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberDialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberStaggeredItemAnimation

@Composable
fun UnhideFoldersDialog(
    rootFolderUri: Uri?,
    currentHistory: List<Triple<Uri, String, Int>>,
    folderScanner: FolderScanner,
    onDismiss: () -> Unit,
    onUnhideFolders: (List<Pair<Uri, String>>) -> Unit,
    getFolderIcon: (Uri) -> Int
) {
    var hiddenFolders by remember { mutableStateOf<List<Pair<Uri, String>>>(emptyList()) }
    var selectedFolders by remember { mutableStateOf<List<Pair<Uri, String>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val dialogAnim = rememberDialogAnimation()
    LaunchedEffect(rootFolderUri) {
        if (rootFolderUri != null) {
            isLoading = true
            hiddenFolders = folderScanner.findHiddenFolders(rootFolderUri, currentHistory)
            isLoading = false
        }
    }
    val contentAnim = rememberContentAnimation(
        trigger = !isLoading,
        delayMillis = 100L
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.dialogAnimation(dialogAnim),
            shape = RoundedCornerShape(16.dp),
            color = ThemeColors.PureWhite,
            elevation = 8.dp)
        {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ThemeColors.AppBackground)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                ThemeColors.AccentGreen.copy(alpha = 0.1f),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = ThemeColors.AccentGreen
                        )
                    }
                    Text(
                        text = stringResource(R.string.unhide_folders_title),
                        style = MaterialTheme.typography.h6.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = ThemeColors.TextPrimary
                    )
                }
                Divider(color = ThemeColors.BorderLight, thickness = 1.dp)

                Column(modifier =
                    Modifier.padding(horizontal = 16.dp,
                        vertical = 12.dp)
                    .contentAnimation(contentAnim)

                )
                {
                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(
                                                ThemeColors.SurfaceBackground,
                                                RoundedCornerShape(16.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.FolderOpen,
                                            null,
                                            Modifier.size(32.dp),
                                            ThemeColors.TextTertiary
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.scanning_hidden_folders),
                                        style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                                        color = ThemeColors.TextSecondary
                                    )
                                }
                            }
                        }

                        hiddenFolders.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(
                                                ThemeColors.SurfaceBackground,
                                                RoundedCornerShape(16.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.FolderOpen,
                                            null,
                                            Modifier.size(32.dp),
                                            ThemeColors.TextTertiary
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.no_hidden_folders_found),
                                        style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                                        color = ThemeColors.TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = stringResource(R.string.all_folders_visible),
                                        style = MaterialTheme.typography.body2,
                                        color = ThemeColors.TextTertiary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = stringResource(R.string.select_folders_restore),
                                style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium),
                                color = ThemeColors.TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.folders_added_in_order),
                                style = MaterialTheme.typography.body2,
                                color = ThemeColors.TextTertiary
                            )
                            Spacer(Modifier.height(12.dp))

                            LazyColumn(
                                modifier = Modifier.height(220.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                itemsIndexed(
                                    items = hiddenFolders,
                                    key = { _, pair -> pair.first }
                                ) { index, (uri, name) ->

                                    val isSelected = selectedFolders.any { it.first == uri }
                                    val selectionIndex =
                                        selectedFolders.indexOfFirst { it.first == uri }




                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedFolders = if (isSelected) {
                                                    selectedFolders.filter { it.first != uri }
                                                } else selectedFolders + (uri to name)
                                            },
                                        backgroundColor = if (isSelected)
                                            ThemeColors.AccentGreen.copy(alpha = 0.08f) else ThemeColors.SurfaceAltBackground,
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = 0.dp,
                                        border = if (isSelected)
                                            BorderStroke(1.dp, ThemeColors.AccentGreen.copy(alpha = 0.3f))
                                        else BorderStroke(1.dp, ThemeColors.BorderLight)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .background(
                                                        if (isSelected) ThemeColors.AccentGreen.copy(alpha = 0.15f)
                                                        else ThemeColors.SurfaceBackground,
                                                        RoundedCornerShape(11.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = getFolderIcon(uri)),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(22.dp),
                                                    tint = Color.Unspecified
                                                )
                                            }
                                            Spacer(Modifier.width(14.dp))
                                            Text(
                                                text = name,
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.subtitle2.copy(
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = ThemeColors.TextPrimary
                                            )

                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .background(
                                                            ThemeColors.AccentGreen.copy(alpha = 0.2f),
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${selectionIndex + 1}",
                                                        style = MaterialTheme.typography.caption.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = ThemeColors.AccentGreen
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier.size(24.dp)
                                                        .background(ThemeColors.AccentGreen, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        stringResource(R.string.selected),
                                                        tint = ThemeColors.PureWhite,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        elevation = ButtonDefaults.elevation(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = ThemeColors.NeutralGray,
                            contentColor = ThemeColors.PureWhite
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.cancel)) }

                    Spacer(Modifier.weight(1f))

                    Button(
                        enabled = selectedFolders.isNotEmpty() && !isLoading,
                        onClick = { onUnhideFolders(selectedFolders) },
                        modifier = Modifier.widthIn(min = 140.dp),
                        elevation = ButtonDefaults.elevation(
                            defaultElevation = 6.dp,
                        ),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = ThemeColors.AccentGreen,
                            contentColor = ThemeColors.PureWhite
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.unhide_selected)) }
                }
            }
        }
    }
}
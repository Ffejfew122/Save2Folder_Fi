import android.net.Uri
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
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ZouhairZApps.Save2Folder.ui.theme.*

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.*
import androidx.compose.ui.window.Dialog
import com.ZouhairZApps.Save2Folder.R
import com.ZouhairZApps.Save2Folder.composables.animations.rememberDialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberContentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberStaggeredItemAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.dialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.contentAnimation
import androidx.compose.foundation.lazy.itemsIndexed

@Composable
fun HideFoldersDialog(
    visibleFolders: List<Triple<Uri, String, Int>>,
    onDismiss: () -> Unit,
    onHideFolders: (List<Pair<Uri, String>>) -> Unit,
    getFolderIcon: (Uri) -> Int
) {
    val dialogAnim = rememberDialogAnimation()
    val contentAnim = rememberContentAnimation(
        trigger = true,      // if you ever need to re-runed, flip a token boolean
        delayMillis = 100L
    )
    var selectedFolders by remember { mutableStateOf<Set<Uri>>(emptySet()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.dialogAnimation(dialogAnim),
            shape = RoundedCornerShape(16.dp),
            color = ThemeColors.PureWhite,
            elevation = 8.dp
        ) {
            Column {
                // Edge-to-edge header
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
                            .background(ThemeColors.AccentPurple.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = ThemeColors.AccentPurple
                        )
                    }
                    Text(
                        text = stringResource(R.string.hide_folders_title),
                        style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                        color = ThemeColors.TextPrimary
                    )
                }
                Divider(color = ThemeColors.BorderLight, thickness = 1.dp)

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    .contentAnimation(contentAnim)
                ) {
                    if (visibleFolders.isEmpty()) {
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
                                        .background(ThemeColors.SurfaceBackground, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.FolderOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = ThemeColors.TextTertiary
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.no_folders_available_to_hide),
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
                    } else {
                        // Aligned instructions
                        Text(
                            text = stringResource(R.string.select_folders_to_hide),
                            style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium),
                            color = ThemeColors.TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.hidden_folders_restorable),
                            style = MaterialTheme.typography.body2,
                            color = ThemeColors.TextTertiary
                        )
                        Spacer(Modifier.height(12.dp))

                        LazyColumn(
                            modifier = Modifier.height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(
                                items = visibleFolders,
                                key = { _, triple -> triple.first } // stable key by Uri
                            ) { index, (uri, name, count) ->

                                val isSelected = uri in selectedFolders

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedFolders = if (isSelected) selectedFolders - uri else selectedFolders + uri
                                        },
                                    backgroundColor = if (isSelected) ThemeColors.AccentPurple.copy(alpha = 0.08f) else ThemeColors.SurfaceAltBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = 0.dp,
                                    border = if (isSelected)
                                        BorderStroke(1.dp, ThemeColors.AccentPurple.copy(alpha = 0.3f))
                                    else
                                        BorderStroke(1.dp, ThemeColors.BorderLight)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(
                                                    if (isSelected) ThemeColors.AccentPurple.copy(alpha = 0.15f) else ThemeColors.SurfaceBackground,
                                                    RoundedCornerShape(11.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = getFolderIcon(uri)),
                                                contentDescription = null,
                                                modifier = Modifier.size(22.dp),
                                                tint = ThemeColors.Unspecified
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.subtitle2.copy(fontWeight = FontWeight.Medium),
                                                color = ThemeColors.TextPrimary
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = pluralStringResource(R.plurals.photo_count, count, count),
                                                style = MaterialTheme.typography.caption,
                                                color = ThemeColors.TextTertiary
                                            )
                                        }
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(ThemeColors.AccentPurple, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = stringResource(R.string.selected),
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

                // Buttons aligned to end and consistently padded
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
                        colors = ButtonDefaults.buttonColors(backgroundColor = ThemeColors.NeutralGray, contentColor = ThemeColors.PureWhite),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.cancel)) }

                    Spacer(Modifier.weight(1f))

                    Button(
                        enabled = selectedFolders.isNotEmpty(),
                        onClick = {
                            val foldersToHide = visibleFolders
                                .filter { it.first in selectedFolders }
                                .map { it.first to it.second }
                            onHideFolders(foldersToHide)
                        },
                        modifier = Modifier.widthIn(min = 140.dp),
                        elevation = ButtonDefaults.elevation(
                            defaultElevation = 6.dp,
                        ),
                        colors = ButtonDefaults.buttonColors(backgroundColor = ThemeColors.AccentPurple, contentColor = ThemeColors.PureWhite),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.hide_selected)) }
                }
            }
        }
    }
}
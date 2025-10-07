package com.ZouhairZApps.Save2Folder.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ZouhairZApps.Save2Folder.ui.theme.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ZouhairZApps.Save2Folder.R
import androidx.compose.material.Card


import androidx.compose.ui.window.Dialog
import androidx.compose.material.Surface
import androidx.compose.material.Divider

@Composable
fun DeletePhotosConfirmationDialog(
    photoCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ThemeColors.PureWhite,
            elevation = 8.dp
        ) {
            Column {
                // Edge-to-edge header (matches HideFoldersDialog)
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
                                ThemeColors.AccentOrange.copy(alpha = 0.1f),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = ThemeColors.AccentOrange
                        )
                    }
                    Text(
                        text = stringResource(R.string.delete_photos_title),
                        style = MaterialTheme.typography.h6.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = ThemeColors.TextPrimary
                    )
                }
                Divider(color = ThemeColors.BorderLight, thickness = 1.dp)

                // Body
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.confirm_delete_photos,
                            photoCount,
                            photoCount
                        ),
                        style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium),
                        color = ThemeColors.TextSecondary
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = ThemeColors.WarningBackground,
                        shape = RoundedCornerShape(10.dp),
                        elevation = 0.dp,
                        border = BorderStroke(1.dp, ThemeColors.AccentOrange.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = ThemeColors.AccentOrange
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.action_cannot_be_undone),
                                    style = MaterialTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                                    color = ThemeColors.AccentOrange
                                )
                                Text(
                                    text = stringResource(R.string.photos_removed_warning),
                                    style = MaterialTheme.typography.caption,
                                    color = ThemeColors.WarningText
                                )
                            }
                        }
                    }
                }

                // Buttons aligned to end (matches HideFoldersDialog)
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
                        onClick = onConfirm,
                        modifier = Modifier.widthIn(min = 140.dp),
                        elevation = ButtonDefaults.elevation(
                            defaultElevation = 12.dp,
                        ),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = ThemeColors.AccentOrange,
                            contentColor = ThemeColors.PureWhite
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.delete)) }
                }
            }
        }
    }
}

package com.ZouhairZApps.Save2Folder.composables

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ZouhairZApps.Save2Folder.R
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import com.ZouhairZApps.Save2Folder.ui.theme.*
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors

enum class WelcomeStep { NAME, ICON, PERMISSION }

@Composable
fun SetupWelcomeDialog(
    step: WelcomeStep,
    firstFolderName: String,
    selectedIconRes: Int = R.drawable.ic_folder,
    availableIcons: List<Int> = emptyList(),
    isBusy: Boolean,
    showSuccess: Boolean,
    onNameChange: (String) -> Unit,
    onIconSelected: (Int) -> Unit = {},
    onContinueFromName: () -> Unit,
    onContinueFromIcon: () -> Unit = {},
    onBackToName: () -> Unit,
    onBackToIcon: () -> Unit = {},
    onAllowAccessClick: () -> Unit,
    onDone: () -> Unit,
    onDismiss: () -> Unit,
    onSkip: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            // Only allow dismissing if not busy and user explicitly wants to skip
        },
        title = {
            Text(
                when {
                    showSuccess -> stringResource(R.string.all_set)
                    step == WelcomeStep.NAME -> stringResource(R.string.welcome_to_app, stringResource(R.string.app_name))
                    step == WelcomeStep.ICON -> stringResource(R.string.choose_folder_icon)
                    else -> stringResource(R.string.one_last_step)
                },
                style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    showSuccess -> {
                        Text(stringResource(R.string.root_folder_label))
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.first_folder_label, firstFolderName))
                    }
                    step == WelcomeStep.NAME -> {
                        Text(stringResource(R.string.setup_instructions_1))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = firstFolderName,
                            onValueChange = onNameChange,
                            singleLine = true,
                            label = { Text(stringResource(R.string.folder_name_label)) },
                            placeholder = { Text(stringResource(R.string.folder_name_examples)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        if (firstFolderName.isBlank()) {
                            Text(stringResource(R.string.enter_folder_name_error), color = MaterialTheme.colors.error)
                        }
                    }
                    step == WelcomeStep.ICON -> {
                        Text(stringResource(R.string.choose_icon_for_folder, firstFolderName))
                        Spacer(Modifier.height(16.dp))

                        // Icon selection grid (reusing existing logic)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier
                                .height(200.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(availableIcons) { iconRes ->
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            if (iconRes == selectedIconRes)
                                                ThemeColors.AccentPurple.copy(alpha = 0.3f)
                                            else ThemeColors.NeutralGray.copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onIconSelected(iconRes) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = iconRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = ThemeColors.Unspecified
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Text(stringResource(R.string.setup_instructions_2))
                        Spacer(Modifier.height(12.dp))
                        if (isBusy) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(stringResource(R.string.creating_save2folder))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                showSuccess -> {
                    Button(onClick = onDone, shape = RoundedCornerShape(8.dp)) {
                        Text(stringResource(R.string.start_using_app))
                    }
                }
                step == WelcomeStep.NAME -> {
                    Button(
                        onClick = onContinueFromName,
                        enabled = firstFolderName.isNotBlank(),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.continue_button)) }
                }
                step == WelcomeStep.ICON -> {
                    Button(
                        onClick = onContinueFromIcon,
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.continue_button)) }
                }
                else -> {
                    Button(
                        onClick = onAllowAccessClick,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(8.dp)
                    ) { Text(stringResource(R.string.allow_access_photos)) }
                }
            }
        },
        dismissButton = {
            if (!showSuccess) {
                Row {
                    when (step) {
                        WelcomeStep.ICON -> {
                            TextButton(onClick = onBackToName, enabled = !isBusy) {
                                Text(stringResource(R.string.back))
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        WelcomeStep.PERMISSION -> {
                            TextButton(onClick = onBackToIcon, enabled = !isBusy) {
                                Text(stringResource(R.string.back))
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        else -> {}
                    }
                    TextButton(onClick = onSkip, enabled = !isBusy) {
                        Text(stringResource(R.string.skip_for_now))
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )
}



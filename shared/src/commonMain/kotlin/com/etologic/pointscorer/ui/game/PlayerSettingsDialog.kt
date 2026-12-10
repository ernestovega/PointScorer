package com.etologic.pointscorer.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.etologic.pointscorer.data.PlayerBackground
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.background
import com.etologic.pointscorer.resources.background_none
import com.etologic.pointscorer.resources.background_photo
import com.etologic.pointscorer.resources.background_shield
import com.etologic.pointscorer.resources.background_shield_blue
import com.etologic.pointscorer.resources.background_shield_bronze
import com.etologic.pointscorer.resources.background_shield_gold
import com.etologic.pointscorer.resources.background_shield_green
import com.etologic.pointscorer.resources.background_shield_purple
import com.etologic.pointscorer.resources.background_shield_red
import com.etologic.pointscorer.resources.cancel
import com.etologic.pointscorer.resources.choose_photo
import com.etologic.pointscorer.resources.color
import com.etologic.pointscorer.resources.edit_player
import com.etologic.pointscorer.resources.player_name
import com.etologic.pointscorer.resources.save
import com.etologic.pointscorer.ui.newgame.ColorDot
import com.etologic.pointscorer.ui.newgame.NewGameViewModel.Companion.MAX_NAME_LENGTH
import com.etologic.pointscorer.ui.theme.PlayerColors
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSettingsDialog(
    player: PlayerEntity,
    onDismiss: () -> Unit,
    onSave: (PlayerEntity) -> Unit,
    /** Copies a picked picture into the app and returns its background value. */
    onImportPhoto: suspend (PlatformFile) -> String,
) {
    // TextFieldState, not value/onValueChange: the old overload never gets idle inside a dialog in
    // Robolectric tests (Compose 1.13), and this one handles the max length as an input transformation.
    val name = remember(player.id) { TextFieldState(player.name) }
    var color by remember(player.id) { mutableStateOf(player.color) }
    var background by remember(player.id) { mutableStateOf(player.background) }
    var importing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val photoPicker = rememberFilePickerLauncher(type = FileKitType.Image) { picked ->
        if (picked != null) {
            importing = true
            scope.launch {
                runCatching { onImportPhoto(picked) }.onSuccess { background = it }
                importing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.edit_player)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    state = name,
                    inputTransformation = InputTransformation.maxLengthTrim(MAX_NAME_LENGTH),
                    label = { Text(stringResource(Res.string.player_name)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    modifier = Modifier.fillMaxWidth().testTag("editName"),
                )
                SectionTitle(Res.string.color)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerColors.forEachIndexed { i, option ->
                        ColorDot(color = option, selected = option == color, onClick = { color = option }, modifier = Modifier.testTag("color_$i"))
                    }
                }
                SectionTitle(Res.string.background)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerBackground.BUILT_IN.forEach { option ->
                        BackgroundOption(
                            background = option,
                            selected = option == background,
                            label = stringResource(backgroundLabel(option)),
                            onClick = { background = option },
                        )
                    }
                    val photo = background.takeIf { PlayerBackground.photoFileName(it) != null }
                        ?: player.background.takeIf { PlayerBackground.photoFileName(it) != null }
                    if (photo != null) {
                        BackgroundOption(
                            background = photo,
                            selected = photo == background,
                            label = stringResource(Res.string.background_photo),
                            onClick = { background = photo },
                        )
                    }
                }
                OutlinedButton(
                    onClick = { photoPicker.launch() },
                    enabled = !importing,
                    modifier = Modifier.padding(top = 12.dp).testTag("choosePhoto"),
                ) {
                    if (importing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(stringResource(Res.string.choose_photo))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(player.copy(name = name.text.toString().trim().ifEmpty { player.name }, color = color, background = background))
                },
                enabled = !importing,
                modifier = Modifier.testTag("savePlayer"),
            ) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}

@Composable
private fun SectionTitle(text: StringResource) {
    Text(stringResource(text), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

private fun backgroundLabel(background: String): StringResource = when (background) {
    "shield_gold" -> Res.string.background_shield_gold
    "shield_bronze" -> Res.string.background_shield_bronze
    "shield_red" -> Res.string.background_shield_red
    "shield_blue" -> Res.string.background_shield_blue
    "shield_green" -> Res.string.background_shield_green
    "shield_purple" -> Res.string.background_shield_purple
    PlayerBackground.NONE -> Res.string.background_none
    else -> Res.string.background_shield
}

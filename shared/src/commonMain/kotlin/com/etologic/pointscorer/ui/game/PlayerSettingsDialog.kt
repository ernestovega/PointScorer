package com.etologic.pointscorer.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.cancel
import com.etologic.pointscorer.resources.color
import com.etologic.pointscorer.resources.edit_player
import com.etologic.pointscorer.resources.player_name
import com.etologic.pointscorer.resources.save
import com.etologic.pointscorer.ui.newgame.ColorDot
import com.etologic.pointscorer.ui.newgame.NewGameViewModel.Companion.MAX_NAME_LENGTH
import com.etologic.pointscorer.ui.theme.PlayerColors
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSettingsDialog(player: PlayerEntity, onDismiss: () -> Unit, onSave: (PlayerEntity) -> Unit) {
    // TextFieldState, not value/onValueChange: the old overload never gets idle inside a dialog in
    // Robolectric tests (Compose 1.13), and this one handles the max length as an input transformation.
    val name = remember(player.id) { TextFieldState(player.name) }
    var color by remember(player.id) { mutableStateOf(player.color) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.edit_player)) },
        text = {
            Column {
                OutlinedTextField(
                    state = name,
                    inputTransformation = InputTransformation.maxLengthTrim(MAX_NAME_LENGTH),
                    label = { Text(stringResource(Res.string.player_name)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    modifier = Modifier.fillMaxWidth().testTag("editName"),
                )
                Text(stringResource(Res.string.color), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerColors.forEach { option ->
                        ColorDot(color = option, selected = option == color, onClick = { color = option })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(player.copy(name = name.text.toString().trim().ifEmpty { player.name }, color = color)) },
                modifier = Modifier.testTag("savePlayer"),
            ) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}

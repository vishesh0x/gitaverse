package `in`.visheshraghuvanshi.gitaverse.feature.me

import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import `in`.visheshraghuvanshi.gitaverse.R

/*
 * Passwords live only in plain remember() state (never saved across a restart) and are handed on as CharArrays.
 */

/**
 * Before a backup: an optional password. Empty means an ordinary, readable file; otherwise it is asked twice so a typo
 * cannot lock the reader out of their own notes.
 */
@Composable
fun BackupPasswordDialog(onContinue: (CharArray?) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    val mismatch = password.isNotEmpty() && again.isNotEmpty() && password != again
    val canContinue = password.isEmpty() || password == again
    val go = { if (canContinue) onContinue(password.takeIf { it.isNotEmpty() }?.toCharArray()) }

    PasswordDialogFrame(
        title = stringResource(R.string.backup_password_title),
        message = stringResource(R.string.backup_password_message),
        confirm = stringResource(if (password.isEmpty()) R.string.backup_without_password else R.string.backup_with_password),
        confirmEnabled = canContinue,
        onConfirm = go,
        onDismiss = onDismiss,
    ) { focus ->
        PasswordField(password, { password = it }, stringResource(R.string.backup_password_field), Modifier.focusRequester(focus), ImeAction.Next)
        PasswordField(
            again, { again = it }, stringResource(R.string.backup_password_again),
            imeAction = ImeAction.Done, onDone = go,
            error = if (mismatch) stringResource(R.string.backup_password_mismatch) else null,
        )
    }
}

/** Opening a protected backup. [wrong] shows under the field after a failed try; [busy] while the key is worked out. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UnlockBackupDialog(wrong: Boolean, busy: Boolean, onUnlock: (CharArray) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    val go = { if (password.isNotEmpty() && !busy) onUnlock(password.toCharArray()) }
    PasswordDialogFrame(
        title = stringResource(R.string.backup_unlock_title),
        message = stringResource(R.string.backup_unlock_message),
        confirm = stringResource(R.string.backup_unlock),
        confirmEnabled = password.isNotEmpty() && !busy,
        onConfirm = go,
        onDismiss = onDismiss,
    ) { focus ->
        PasswordField(
            password, { password = it }, stringResource(R.string.backup_password_field), Modifier.focusRequester(focus),
            ImeAction.Done, onDone = go,
            error = if (wrong && !busy) stringResource(R.string.backup_wrong_password) else null,
        )
        if (busy) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
    }
}

@Composable
private fun PasswordDialogFrame(
    title: String,
    message: String,
    confirm: String,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    fields: @Composable (FocusRequester) -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            Modifier.padding(horizontal = 24.dp).widthIn(max = 420.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall)
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                fields(focus)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.backup_cancel)) }
                    TextButton(onClick = onConfirm, enabled = confirmEnabled) { Text(confirm) }
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction,
    onDone: () -> Unit = {},
    error: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 128) onValueChange(it) },
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        shape = corners(28.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction, autoCorrectEnabled = false),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

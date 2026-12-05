package `in`.visheshraghuvanshi.gitaverse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.icon.AppIcon
import `in`.visheshraghuvanshi.gitaverse.core.icon.AppIcons

/** The launcher icons, each drawn as it will look (the artwork on its background), the current one ringed. */
@Composable
fun AppIconPicker(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var current by remember { mutableStateOf(AppIcons.current(context)) }
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppIcon.entries.forEach { icon ->
            val selected = icon == current
            val name = stringResource(icon.label)
            val source = remember { MutableInteractionSource() }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = { AppIcons.set(context, icon); current = icon },
                    modifier = Modifier
                        .size(60.dp)
                        .pressScale(source)
                        .semantics { role = Role.RadioButton; this.selected = selected; contentDescription = name },
                    shape = CircleShape,
                    color = colorResource(icon.background),
                    border = BorderStroke(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    interactionSource = source,
                ) {
                    // The foreground fills 108dp of which the middle 72dp shows: scale it the same way.
                    Image(painterResource(R.mipmap.ic_launcher_foreground), null, Modifier.fillMaxSize())
                }
                Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

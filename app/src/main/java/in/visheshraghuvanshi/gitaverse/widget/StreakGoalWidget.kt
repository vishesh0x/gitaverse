package `in`.visheshraghuvanshi.gitaverse.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.ColorFilter
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import kotlinx.coroutines.flow.first
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings
import `in`.visheshraghuvanshi.gitaverse.domain.model.ReadingProgress

private data class StreakData(val streak: Int, val today: Int, val goal: Int, val look: WidgetLook)

/**
 * The reading streak and today's progress towards the daily goal, drawn like a card of the theme chosen in the app.
 * Tapping carries on reading where the reader left off. Before the first verse of the day it says what to do (keep
 * the streak, or start one) instead of "0 of 3"; a lapsed streak shows a grey flame. The small size keeps to one short
 * progress line so everything fits a 2x2 square; a taller one has bigger numbers.
 */
class StreakGoalWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(Small, Wide, Tall, DpSize(Wide.width, Tall.height)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val c = container(context)
        val settings = widgetRead(UserSettings()) { c.userRepository.settings.first() }
        val progress = widgetRead(ReadingProgress()) { c.userRepository.progress.first() }
        val data = StreakData(progress.streakDays, progress.versesToday, settings.dailyGoal.coerceAtLeast(1), settings.widgetLook())
        provideContent { GitaWidgetTheme(data.look) { Content(data) } }
    }

    @Composable
    private fun Content(d: StreakData) {
        val colors = GlanceTheme.colors
        val context = LocalContext.current
        val size = LocalSize.current
        val wide = size.width >= Wide.width
        val tall = size.height >= Tall.height
        val done = d.today >= d.goal
        val fraction = (d.today.toFloat() / d.goal).coerceIn(0f, 1f)
        val progressText = when {
            done && wide -> context.getString(R.string.widget_streak_goal_reached_today)
            done -> context.getString(R.string.widget_streak_goal_reached)
            // Nothing read yet today: say what to do, not "0 of 3".
            d.today == 0 && d.streak > 0 -> context.getString(if (wide) R.string.widget_streak_keep_it else R.string.widget_streak_keep_it_short)
            d.today == 0 -> context.getString(if (wide) R.string.widget_streak_start else R.string.widget_streak_start_short)
            wide -> context.resources.getQuantityString(R.plurals.widget_streak_verses_today, d.goal, d.today, d.goal)
            else -> context.resources.getQuantityString(R.plurals.widget_streak_today, d.goal, d.today, d.goal)
        }
        val frame = WidgetFrameStyle.of(d.look.theme)
        val padding = if (wide) 16.dp else 14.dp
        val inner = (size.width - frame.horizontalInset - padding * 2).coerceAtLeast(40.dp)
        // Wide: two columns with a 16dp gap. Small: one column as wide as the widget.
        val column = if (wide) (inner - 16.dp) / 2 else inner
        val numberSize = when { tall -> 52f; wide -> 40f; else -> 30f }
        val flame = when { tall -> 38.dp; wide -> 30.dp; else -> 24.dp }
        val streakLabel = context.resources.getQuantityString(R.plurals.widget_streak_days, d.streak, d.streak)
        val description = "$streakLabel. $progressText"

        @Composable fun Streak() {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_flame),
                    contentDescription = null,
                    // A dead streak's flame is grey: it lights up again with the first verse.
                    colorFilter = ColorFilter.tint(if (d.streak > 0) colors.tertiary else colors.outline),
                    modifier = GlanceModifier.size(flame),
                )
                Spacer(GlanceModifier.width(6.dp))
                WidgetText(d.streak.toString(), colors.onTertiaryContainer, numberSize, column - flame - 6.dp, weight = FontWeight.Bold)
            }
            WidgetText(context.getString(R.string.widget_streak_day_streak), colors.onTertiaryContainer, if (wide) 13f else 12f, column, weight = FontWeight.Medium)
        }

        @Composable fun Progress() {
            WidgetText(progressText, colors.onTertiaryContainer, if (wide) 13f else 11f, column, weight = FontWeight.Medium, maxLines = if (wide || tall) 2 else 1)
            Spacer(GlanceModifier.height(if (wide) 8.dp else 4.dp))
            LinearProgressIndicator(
                progress = fraction,
                modifier = GlanceModifier.fillMaxWidth(),
                color = colors.tertiary,
                backgroundColor = colors.surface,
            )
        }

        WidgetFrame(frame, colors.tertiaryContainer, padding, openAppAction(context, AppWindows.ACTION_CONTINUE_READING), description) {
            if (wide) {
                Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Column(GlanceModifier.defaultWeight()) { Streak() }
                    Spacer(GlanceModifier.width(16.dp))
                    Column(GlanceModifier.defaultWeight()) { Progress() }
                }
            } else {
                Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Streak()
                    Spacer(GlanceModifier.height(if (tall) 14.dp else 6.dp))
                    Progress()
                }
            }
        }
    }

    companion object {
        val Small = DpSize(110.dp, 110.dp)
        val Wide = DpSize(250.dp, 110.dp)
        val Tall = DpSize(110.dp, 200.dp)
    }
}

class StreakGoalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakGoalWidget()
}

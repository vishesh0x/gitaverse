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
        val innerHeight = (size.height - frame.verticalInset - padding * 2).value.coerceAtLeast(40f)
        // Wide: two columns with a 16dp gap. Small: one column as wide as the widget.
        val column = if (wide) (inner - 16.dp) / 2 else inner
        val numberSize = when { tall -> 52f; wide -> 40f; else -> 30f }
        // The flame gives up room before the number does: at most 28% of a column (a narrow tall widget).
        val flame = minOf(when { tall -> 38.dp; wide -> 30.dp; else -> 24.dp }, column * 0.28f).coerceAtLeast(18.dp)
        val streakLabel = context.resources.getQuantityString(R.plurals.widget_streak_days, d.streak, d.streak)
        val description = "$streakLabel. $progressText"

        // Everything is measured first, so what does not fit (large phone font, long words, a 5-digit streak) is
        // shrunk or left out instead of being cut off at the widget's edge. The progress bar always stays.
        val streakText = if (d.streak > 9999) "9999+" else d.streak.toString()
        val number = rememberFittedText(streakText, listOf(1f, 0.8f, 0.65f, 0.52f, 0.42f, 0.34f, 0.28f, 0.24f).map { numberSize * it }, column - flame - 6.dp, FontWeight.Bold)
        val label = rememberWidgetText(context.getString(R.string.widget_streak_day_streak), if (wide) 13f else 12f, column, FontWeight.Medium)
        val progressSize = if (wide) 13f else 11f
        val bar = 6f
        val barGap = if (wide) 8f else 4f
        val numberRow = maxOf(number.heightDp, flame.value)
        val sectionGap = if (tall) 14f else 6f
        val progressRoom = if (wide) innerHeight - bar - barGap else innerHeight - numberRow - sectionGap - bar - barGap
        val progressLines = linesFor(progressRoom - (if (wide) 0f else label.heightDp), progressSize, column, if (wide || tall) 2 else 1)
        val progress = rememberWidgetText(progressText, progressSize, column, FontWeight.Medium, progressLines.coerceAtLeast(1))
        val showProgressText = progressLines >= 1
        val showLabel = if (wide) numberRow + label.heightDp <= innerHeight
            else numberRow + label.heightDp + sectionGap + (if (showProgressText) progress.heightDp else 0f) + bar + barGap <= innerHeight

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
                WidgetText(number, streakText, colors.onTertiaryContainer)
            }
            if (showLabel) WidgetText(label, context.getString(R.string.widget_streak_day_streak), colors.onTertiaryContainer)
        }

        @Composable fun Progress() {
            if (showProgressText) {
                WidgetText(progress, progressText, colors.onTertiaryContainer)
                Spacer(GlanceModifier.height(barGap.dp))
            }
            LinearProgressIndicator(
                progress = fraction,
                modifier = GlanceModifier.fillMaxWidth().height(bar.dp),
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
                    Spacer(GlanceModifier.height(sectionGap.dp))
                    Progress()
                }
            }
        }
    }

    /** How many lines (up to [max]) of text this size fit in [room] dp; 0 when not even one does. */
    @Composable
    private fun linesFor(room: Float, sizeSp: Float, width: androidx.compose.ui.unit.Dp, max: Int): Int {
        val one = rememberWidgetText("कA", sizeSp, width, FontWeight.Medium).heightDp
        val two = rememberWidgetText("कA\nकA", sizeSp, width, FontWeight.Medium, maxLines = 2).heightDp
        if (room < one) return 0
        return (1 + ((room - one) / (two - one).coerceAtLeast(1f)).toInt()).coerceAtMost(max)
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

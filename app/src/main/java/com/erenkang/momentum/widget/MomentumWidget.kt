package com.erenkang.momentum.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.erenkang.momentum.MainActivity
import com.erenkang.momentum.R
import com.erenkang.momentum.data.Habit
import com.erenkang.momentum.data.HabitRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class MomentumWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MomentumWidget()
}

/** Home screen widget: today's progress and the first few habits. */
class MomentumWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val habits = HabitRepository(context).habits.first().filterNot { it.archived }
        val today = LocalDate.now().toEpochDay()
        provideContent {
            GlanceTheme {
                WidgetContent(habits = habits, today = today)
            }
        }
    }
}

@Composable
private fun WidgetContent(habits: List<Habit>, today: Long) {
    val context = LocalContext.current
    val done = habits.count { it.isDoneOn(today) }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = "$done/${habits.size}",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
            )
        }

        Spacer(GlanceModifier.height(8.dp))

        LinearProgressIndicator(
            progress = if (habits.isEmpty()) 0f else done.toFloat() / habits.size,
            modifier = GlanceModifier.fillMaxWidth().height(6.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant,
        )

        Spacer(GlanceModifier.height(8.dp))

        if (habits.isEmpty()) {
            Text(
                text = context.getString(R.string.empty_title),
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
            )
        } else {
            habits.take(4).forEach { habit ->
                Row(
                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (habit.isDoneOn(today)) "✅" else "⬜",
                        style = TextStyle(fontSize = 12.sp),
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    Text(
                        text = "${habit.emoji} ${habit.name}",
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 13.sp,
                        ),
                    )
                }
            }
            if (habits.size > 4) {
                Text(
                    text = "+${habits.size - 4}",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                )
            }
        }
    }
}

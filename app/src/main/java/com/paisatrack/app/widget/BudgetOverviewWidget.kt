package com.paisatrack.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.paisatrack.app.MainActivity

class BudgetOverviewWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val cycle = prefs[WidgetKeys.CYCLE_LABEL] ?: "This Month"
                val remaining = prefs[WidgetKeys.REMAINING] ?: "₨ 0"
                val income = prefs[WidgetKeys.INCOME] ?: "₨ 0"
                val fixed = prefs[WidgetKeys.FIXED] ?: "₨ 0"
                val daily = prefs[WidgetKeys.DAILY] ?: "₨ 0"
                val pct = (prefs[WidgetKeys.SPENT_PERCENT] ?: 0) / 100f

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(20.dp)
                        .background(GlanceTheme.colors.surface)
                        .padding(14.dp)
                        .clickable(actionStartActivity(openIntent)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "Remaining · $cycle",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = remaining,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "+ Add",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = GlanceModifier
                                .cornerRadius(12.dp)
                                .background(GlanceTheme.colors.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .clickable(
                                    actionStartActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("paisatrack://action/add?type=DAILY_EXPENSE")).apply {
                                            setClass(context, MainActivity::class.java)
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                        }
                                    )
                                )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = pct.coerceIn(0f, 1f),
                        modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                        color = GlanceTheme.colors.primary,
                        backgroundColor = GlanceTheme.colors.surfaceVariant
                    )
                    Spacer(modifier = GlanceModifier.height(10.dp))

                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        WidgetMetric("Income", income, GlanceModifier.defaultWeight())
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        WidgetMetric("Fixed", fixed, GlanceModifier.defaultWeight())
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        WidgetMetric("Daily", daily, GlanceModifier.defaultWeight())
                    }
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun WidgetMetric(label: String, value: String, modifier: GlanceModifier) {
        Column(
            modifier = modifier
                .cornerRadius(12.dp)
                .background(GlanceTheme.colors.surfaceVariant)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 10.sp)
            )
            Text(
                text = value,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

class BudgetOverviewWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BudgetOverviewWidget()
}

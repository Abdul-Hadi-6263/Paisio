package com.paisatrack.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.paisatrack.app.MainActivity

class QuickAddWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(20.dp)
                        .background(GlanceTheme.colors.surface)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickChip(
                        context = context,
                        label = "+ Expense",
                        uri = "paisatrack://action/add?type=DAILY_EXPENSE",
                        isPrimary = true,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    QuickChip(
                        context = context,
                        label = "+ Income",
                        uri = "paisatrack://action/add?type=INCOME",
                        isPrimary = false,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    QuickChip(
                        context = context,
                        label = "Bills",
                        uri = "paisatrack://action/bills",
                        isPrimary = false,
                        modifier = GlanceModifier.defaultWeight()
                    )
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun QuickChip(
        context: Context,
        label: String,
        uri: String,
        isPrimary: Boolean,
        modifier: GlanceModifier
    ) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            setClass(context, MainActivity::class.java)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        Row(
            modifier = modifier
                .cornerRadius(14.dp)
                .background(if (isPrimary) GlanceTheme.colors.primary else GlanceTheme.colors.surfaceVariant)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .clickable(actionStartActivity(intent)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = if (isPrimary) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

class QuickAddWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickAddWidget()
}

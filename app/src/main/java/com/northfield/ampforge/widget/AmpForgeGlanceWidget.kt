package com.northfield.ampforge.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.ampforge.MainActivity
import com.northfield.ampforge.R
import com.northfield.ampforge.data.local.AppPreferencesDataStore
import com.northfield.ampforge.data.local.UserPreferences
import java.util.Locale

class AmpForgeGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AmpForgeGlanceWidget()
}

class AmpForgeGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = AppPreferencesDataStore(context).getSnapshot()
        provideContent {
            PinnedConduitWidgetContent(context = context, prefs = snapshot)
        }
    }
}

@Composable
private fun PinnedConduitWidgetContent(
    context: Context,
    prefs: UserPreferences,
) {
    val isOver = prefs.pinnedStatusLabel.contains("OVER", ignoreCase = true)
    val badgeBg = if (isOver) Color(0xFFB71C1C) else Color(0xFF146C3B)
    val fillFormatted = String.format(Locale.US, "%.1f%%", prefs.pinnedFillPercent)
    val launchIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_OPEN_CONDUIT
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0F1419))
            .cornerRadius(16.dp)
            .padding(14.dp)
            .clickable(actionStartActivity(launchIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.brand_wordmark),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFF8A3D)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = prefs.pinnedStatusLabel,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier
                    .background(badgeBg)
                    .cornerRadius(6.dp)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = prefs.pinnedRacewayLabel,
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = context.getString(R.string.widget_fill_format, fillFormatted, prefs.pinnedJobTitle),
            style = TextStyle(
                color = ColorProvider(Color(0xFFA5B3C2)),
                fontSize = 12.sp,
            ),
            maxLines = 1,
        )
    }
}

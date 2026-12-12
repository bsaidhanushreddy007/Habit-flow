package com.habitflow.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceComposable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp

class HabitFlowWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(
                        ColorProvider(
                            android.graphics.Color.rgb(237, 231, 255)
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text("HabitFlow ✨")

                Spacer(GlanceModifier.height(6.dp))

                Text("Your daily habits")

                Spacer(GlanceModifier.height(6.dp))

                Text("Open HabitFlow to check today's progress")
            }
        }
    }
}

class HabitFlowWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget =
        HabitFlowWidget()
}

package com.northfield.treadpsi.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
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
import com.northfield.treadpsi.MainActivity
import com.northfield.treadpsi.R
import com.northfield.treadpsi.TreadPsiApp
import com.northfield.treadpsi.domain.engine.TirePressureEngine
import com.northfield.treadpsi.domain.engine.WaxLogEntrySnapshot
import com.northfield.treadpsi.domain.engine.WaxTrackerEngine
import com.northfield.treadpsi.domain.model.BikeDiscipline
import com.northfield.treadpsi.domain.model.CasingSetup
import com.northfield.treadpsi.domain.model.ChainSlot
import com.northfield.treadpsi.domain.model.SurfaceCondition
import com.northfield.treadpsi.domain.model.TirePressureInput
import com.northfield.treadpsi.domain.model.WaxEventType
import com.northfield.treadpsi.domain.model.WaxServiceStatus
import com.northfield.treadpsi.domain.model.WheelSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class WidgetSnapshot(
    val bikeName: String,
    val frontValue: String,
    val rearValue: String,
    val unitLabel: String,
    val waxCountdownText: String,
    val isOverdue: Boolean,
)

class TreadPsiGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) { loadSnapshot(context) }
        provideContent {
            GlanceTheme {
                WidgetCard(snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot {
        val app = context.applicationContext as? TreadPsiApp
            ?: return WidgetSnapshot(
                bikeName = context.getString(R.string.app_name),
                frontValue = "69.0",
                rearValue = "76.5",
                unitLabel = "PSI",
                waxCountdownText = context.getString(R.string.widget_wax_due_soon_fallback),
                isOverdue = false,
            )

        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val dao = app.container.database.treadPsiDao()
        val bikes = dao.getBikesOnce()
        val bike = bikes.firstOrNull { it.id == prefs.activeBikeId } ?: bikes.firstOrNull()

        if (bike == null) {
            return WidgetSnapshot(
                bikeName = context.getString(R.string.app_name),
                frontValue = "69.0",
                rearValue = "76.5",
                unitLabel = if (prefs.useBarUnits) "BAR" else "PSI",
                waxCountdownText = context.getString(R.string.widget_wax_due_soon_fallback),
                isOverdue = false,
            )
        }

        val input = TirePressureInput(
            discipline = enumOrDefault(bike.discipline, BikeDiscipline.ROAD),
            riderWeightKg = bike.riderWeightKg,
            bikeAndGearWeightKg = bike.bikeGearWeightKg,
            wheelSize = enumOrDefault(bike.wheelSize, WheelSize.W700C),
            nominalTireWidthMm = bike.nominalTireWidthMm,
            rimInternalWidthMm = bike.rimInternalWidthMm,
            hooklessRim = bike.hooklessRim,
            casingSetup = enumOrDefault(bike.casingSetup, CasingSetup.TUBELESS),
            surface = enumOrDefault(bike.surfaceCondition, SurfaceCondition.WORN_ASPHALT),
        )
        val result = TirePressureEngine.calculate(input)

        val logs = dao.getWearLogsForBikeOnce(bike.id).map {
            WaxLogEntrySnapshot(
                chainSlot = enumOrDefault(it.chainSlot, ChainSlot.CHAIN_A),
                eventType = enumOrDefault(it.eventType, WaxEventType.RIDE),
                rawKm = it.rawKm,
                effectiveKm = it.effectiveKm,
                chainElongationPct = it.chainElongationPct,
                timestampEpochMs = it.timestampEpochMs,
            )
        }
        val waxSummary = WaxTrackerEngine.summarize(
            activeChainSlot = enumOrDefault(bike.activeChainSlot, ChainSlot.CHAIN_A),
            serviceIntervalKm = bike.waxIntervalKm,
            logsChronologicalAsc = logs,
        )

        val unitLabel = if (prefs.useBarUnits) "BAR" else "PSI"
        val frontVal = if (prefs.useBarUnits) {
            String.format(Locale.US, "%.2f", result.frontBar)
        } else {
            String.format(Locale.US, "%.1f", result.frontPsi)
        }
        val rearVal = if (prefs.useBarUnits) {
            String.format(Locale.US, "%.2f", result.rearBar)
        } else {
            String.format(Locale.US, "%.1f", result.rearPsi)
        }

        val remainingFormatted = if (prefs.useImperialWeightDistance) {
            val miles = waxSummary.remainingKm / WaxTrackerEngine.KM_PER_MILE
            String.format(Locale.US, "%.0f mi", miles)
        } else {
            String.format(Locale.US, "%.0f km", waxSummary.remainingKm)
        }

        val waxText = if (waxSummary.status == WaxServiceStatus.OVERDUE) {
            context.getString(R.string.widget_rewax_due_now)
        } else {
            context.getString(R.string.widget_wax_in_fmt, remainingFormatted)
        }

        return WidgetSnapshot(
            bikeName = bike.name,
            frontValue = frontVal,
            rearValue = rearVal,
            unitLabel = unitLabel,
            waxCountdownText = waxText,
            isOverdue = waxSummary.status == WaxServiceStatus.OVERDUE,
        )
    }

    @Composable
    private fun WidgetCard(snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(16.dp)
                .padding(12.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = snapshot.bikeName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "F ${snapshot.frontValue} ${snapshot.unitLabel}",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "R ${snapshot.rearValue} ${snapshot.unitLabel}",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = snapshot.waxCountdownText,
                style = TextStyle(
                    color = if (snapshot.isOverdue) {
                        GlanceTheme.colors.error
                    } else {
                        GlanceTheme.colors.onSurfaceVariant
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                TreadPsiGlanceWidget().updateAll(context.applicationContext)
            }
        }
    }
}

class TreadPsiWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TreadPsiGlanceWidget()
}

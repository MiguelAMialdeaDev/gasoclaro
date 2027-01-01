package studio.mialdea.gasoclaro.shared.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.Vehicle
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
import studio.mialdea.gasoclaro.core.domain.usecase.Advice
import studio.mialdea.gasoclaro.core.domain.usecase.NearbyStation
import studio.mialdea.gasoclaro.core.domain.usecase.Recommendation
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import studio.mialdea.gasoclaro.shared.format.NumberFormatter
import studio.mialdea.gasoclaro.shared.resources.Res
import studio.mialdea.gasoclaro.shared.resources.advice_stay
import studio.mialdea.gasoclaro.shared.resources.advice_stay_detail
import studio.mialdea.gasoclaro.shared.resources.advice_switch
import studio.mialdea.gasoclaro.shared.resources.advice_switch_detail
import studio.mialdea.gasoclaro.shared.resources.consulted_earlier
import studio.mialdea.gasoclaro.shared.resources.consulted_today
import studio.mialdea.gasoclaro.shared.resources.consulted_yesterday
import studio.mialdea.gasoclaro.shared.resources.data_source
import studio.mialdea.gasoclaro.shared.resources.decimal_separator
import studio.mialdea.gasoclaro.shared.resources.distance_km
import studio.mialdea.gasoclaro.shared.resources.distance_very_close
import studio.mialdea.gasoclaro.shared.resources.empty_detail
import studio.mialdea.gasoclaro.shared.resources.empty_title
import studio.mialdea.gasoclaro.shared.resources.error_no_connection
import studio.mialdea.gasoclaro.shared.resources.error_not_saved
import studio.mialdea.gasoclaro.shared.resources.error_unavailable
import studio.mialdea.gasoclaro.shared.resources.error_unreadable
import studio.mialdea.gasoclaro.shared.resources.fuel_diesel
import studio.mialdea.gasoclaro.shared.resources.fuel_gasoline_95
import studio.mialdea.gasoclaro.shared.resources.fuel_gasoline_98
import studio.mialdea.gasoclaro.shared.resources.fuel_lpg
import studio.mialdea.gasoclaro.shared.resources.loading
import studio.mialdea.gasoclaro.shared.resources.location_unavailable
import studio.mialdea.gasoclaro.shared.resources.months_short
import studio.mialdea.gasoclaro.shared.resources.nearby_title
import studio.mialdea.gasoclaro.shared.resources.origin_device
import studio.mialdea.gasoclaro.shared.resources.origin_valencia
import studio.mialdea.gasoclaro.shared.resources.price_per_litre
import studio.mialdea.gasoclaro.shared.resources.refresh
import studio.mialdea.gasoclaro.shared.resources.refresh_failed
import studio.mialdea.gasoclaro.shared.resources.refreshing
import studio.mialdea.gasoclaro.shared.resources.refuel_cost
import studio.mialdea.gasoclaro.shared.resources.retry
import studio.mialdea.gasoclaro.shared.resources.title
import studio.mialdea.gasoclaro.shared.resources.typical_car
import studio.mialdea.gasoclaro.shared.resources.use_my_location

private val ScreenMargin = 16.dp
private val MaxContentWidth = 600.dp

@Composable
fun HomeScreen(state: HomeState, onIntent: (HomeIntent) -> Unit, onUseMyLocation: () -> Unit) {
    val separator = stringResource(Res.string.decimal_separator)
    val numbers = remember(separator) { NumberFormatter(separator) }

    Scaffold { insets ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(
                    top = insets.calculateTopPadding() + 16.dp,
                    bottom = insets.calculateBottomPadding() + 16.dp,
                ),
            ) {
                item(key = "header") { Header(state, onIntent, onUseMyLocation) }
                when (val content = state.content) {
                    HomeContent.Loading -> item(key = "loading") { Loading() }
                    is HomeContent.Failed -> item(key = "failed") {
                        Message(stringResource(content.reason.label), action = { RetryButton(onIntent) })
                    }
                    HomeContent.NoStations -> item(key = "empty") {
                        Message(
                            title = stringResource(
                                Res.string.empty_title,
                                numbers.short(RecommendStation.DEFAULT_RADIUS_KM),
                            ),
                            detail = stringResource(Res.string.empty_detail),
                        )
                    }
                    is HomeContent.Ready -> readyContent(content, state, numbers, onIntent)
                }
            }
        }
    }
}

private fun LazyListScope.readyContent(
    content: HomeContent.Ready,
    state: HomeState,
    numbers: NumberFormatter,
    onIntent: (HomeIntent) -> Unit,
) {
    content.refreshError?.let { reason ->
        item(key = "refresh-error") {
            Notice(stringResource(Res.string.refresh_failed, stringResource(reason.label).lowercaseFirst()))
        }
    }
    item(key = "advice") { AdviceCard(content.recommendation, state.vehicle, numbers) }
    item(key = "freshness") { Freshness(content.consultedAt, state.isRefreshing, onIntent) }
    item(key = "nearby-title") {
        Text(
            text = stringResource(Res.string.nearby_title, numbers.short(RecommendStation.DEFAULT_RADIUS_KM)),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(horizontal = ScreenMargin)
                .padding(top = 16.dp, bottom = 4.dp)
                .semantics { heading() },
        )
    }
    items(content.recommendation.nearby, key = { it.station.id.value }) { StationRow(it, numbers) }
}

@Composable
private fun Header(state: HomeState, onIntent: (HomeIntent) -> Unit, onUseMyLocation: () -> Unit) {
    Column(Modifier.padding(horizontal = ScreenMargin)) {
        Text(
            text = stringResource(Res.string.title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    if (state.origin == Origin.DEVICE) Res.string.origin_device else Res.string.origin_valencia,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onUseMyLocation) { Text(stringResource(Res.string.use_my_location)) }
        }
        if (state.isLocationUnavailable) {
            Text(
                text = stringResource(Res.string.location_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Fuel.entries.forEach { fuel ->
                FilterChip(
                    selected = fuel == state.fuel,
                    onClick = { onIntent(HomeIntent.SelectFuel(fuel)) },
                    label = { Text(stringResource(fuel.label)) },
                )
            }
        }
    }
}

@Composable
private fun AdviceCard(recommendation: Recommendation, vehicle: Vehicle, numbers: NumberFormatter) {
    val advice = recommendation.advice
    val featured = when (advice) {
        Advice.Stay -> recommendation.reference
        is Advice.Switch -> advice.to
    }
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.padding(ScreenMargin).fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(24.dp).semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = when (advice) {
                    Advice.Stay -> stringResource(Res.string.advice_stay)
                    is Advice.Switch ->
                        stringResource(Res.string.advice_switch, numbers.money(advice.comparison.netSaving))
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(Res.string.price_per_litre, numbers.price(featured.price)),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = TABULAR_FIGURES),
                fontWeight = FontWeight.SemiBold,
            )
            Text(featured.station.brand, style = MaterialTheme.typography.titleMedium)
            Text(featured.station.placeLabel, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = distanceLabel(featured.distanceKm, numbers),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(
                    Res.string.refuel_cost,
                    numbers.money(featured.refuelCost),
                    numbers.short(vehicle.refuelLitres),
                ),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = when (advice) {
                    Advice.Stay -> stringResource(Res.string.advice_stay_detail)
                    is Advice.Switch -> stringResource(
                        Res.string.advice_switch_detail,
                        recommendation.reference.station.brand,
                        numbers.short(advice.comparison.extraKm),
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(
                    Res.string.typical_car,
                    numbers.short(vehicle.refuelLitres),
                    numbers.short(vehicle.litresPer100Km),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Freshness(consultedAt: ConsultedAt, isRefreshing: Boolean, onIntent: (HomeIntent) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = ScreenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(consultedAt.label(), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(Res.string.data_source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = { onIntent(HomeIntent.Refresh) }, enabled = !isRefreshing) {
            Text(stringResource(if (isRefreshing) Res.string.refreshing else Res.string.refresh))
        }
    }
}

@Composable
private fun StationRow(nearby: NearbyStation, numbers: NumberFormatter) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Row(
            modifier = Modifier.padding(horizontal = ScreenMargin, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(nearby.station.brand, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = nearby.station.placeLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = distanceLabel(nearby.distanceKm, numbers),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(Res.string.price_per_litre, numbers.price(nearby.price)),
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TABULAR_FIGURES),
                fontWeight = FontWeight.SemiBold,
            )
        }
        HorizontalDivider(Modifier.padding(horizontal = ScreenMargin))
    }
}

@Composable
private fun Loading() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CircularProgressIndicator()
        Text(stringResource(Res.string.loading), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Message(title: String, detail: String? = null, action: @Composable () -> Unit = {}) {
    Column(
        modifier = Modifier.padding(horizontal = ScreenMargin, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (detail != null) Text(detail, style = MaterialTheme.typography.bodyLarge)
        action()
    }
}

@Composable
private fun RetryButton(onIntent: (HomeIntent) -> Unit) {
    Button(onClick = { onIntent(HomeIntent.Refresh) }) { Text(stringResource(Res.string.retry)) }
}

@Composable
private fun Notice(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(horizontal = ScreenMargin).padding(top = 16.dp).fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun distanceLabel(distanceKm: Double, numbers: NumberFormatter): String =
    if (distanceKm < SHORTEST_SHOWN_KM) {
        stringResource(Res.string.distance_very_close)
    } else {
        stringResource(Res.string.distance_km, numbers.short(distanceKm))
    }

@Composable
private fun ConsultedAt.label(): String = when (this) {
    is ConsultedAt.Today -> stringResource(Res.string.consulted_today, time)
    is ConsultedAt.Yesterday -> stringResource(Res.string.consulted_yesterday, time)
    is ConsultedAt.Earlier -> {
        val monthName = stringArrayResource(Res.array.months_short).getOrElse(month - 1) { month.toString() }
        stringResource(Res.string.consulted_earlier, day, monthName, time)
    }
}

private const val SHORTEST_SHOWN_KM = 0.1
private const val TABULAR_FIGURES = "tnum"

private val Fuel.label: StringResource
    get() = when (this) {
        Fuel.DIESEL -> Res.string.fuel_diesel
        Fuel.GASOLINE_95 -> Res.string.fuel_gasoline_95
        Fuel.GASOLINE_98 -> Res.string.fuel_gasoline_98
        Fuel.LPG -> Res.string.fuel_lpg
    }

private val RefreshResult.Reason.label: StringResource
    get() = when (this) {
        RefreshResult.Reason.NO_CONNECTION -> Res.string.error_no_connection
        RefreshResult.Reason.SOURCE_UNAVAILABLE -> Res.string.error_unavailable
        RefreshResult.Reason.UNREADABLE_DATA -> Res.string.error_unreadable
        RefreshResult.Reason.NOT_SAVED -> Res.string.error_not_saved
    }

private val Station.placeLabel: String
    get() = listOf(address.toSentenceCase(), town).filter { it.isNotBlank() }.joinToString(", ")

/** The official addresses come in capitals, which are slow to read: "CALLE OCHO, 7" to "Calle Ocho, 7". */
private fun String.toSentenceCase(): String =
    lowercase().split(' ').joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }

private fun String.lowercaseFirst(): String = replaceFirstChar { it.lowercase() }

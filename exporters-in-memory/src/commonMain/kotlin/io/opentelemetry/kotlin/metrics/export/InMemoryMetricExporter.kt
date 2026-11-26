package io.opentelemetry.kotlin.metrics.export

import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.metrics.MetricExporter
import io.opentelemetry.kotlin.metrics.data.AggregationTemporality
import io.opentelemetry.kotlin.metrics.data.MetricData
import io.opentelemetry.kotlin.metrics.instrument.InstrumentKind

/**
 * A metric exporter that stores telemetry in memory. This is intended for development/testing
 * rather than production use.
 *
 * https://opentelemetry.io/docs/specs/otel/metrics/sdk_exporters/in-memory/
 */
@ExperimentalApi
public interface InMemoryMetricExporter : MetricExporter {
    /**
     * A snapshot of metrics that have been exported.
     */
    public val exportedMetrics: List<MetricData>

    /**
     * The output temporality for [instrumentKind]. Cumulative for every kind unless a custom
     * function was supplied at construction.
     */
    public fun temporality(instrumentKind: InstrumentKind): AggregationTemporality

    /**
     * The optional default aggregation as a function of instrument kind, or null to use the spec
     * default aggregation.
     *
     * The in-memory exporter stores this function for a metric reader to consult; it does not
     * apply the aggregation itself.
     */
    public val defaultAggregation: ((InstrumentKind) -> Any)?

    /**
     * Clears the snapshot of exported metrics. Does not change the shutdown state.
     */
    public fun reset()
}

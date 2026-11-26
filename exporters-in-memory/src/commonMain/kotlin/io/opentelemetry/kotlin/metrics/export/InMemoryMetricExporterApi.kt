
package io.opentelemetry.kotlin.metrics.export

import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.init.ExportConfigDsl
import io.opentelemetry.kotlin.metrics.data.AggregationTemporality
import io.opentelemetry.kotlin.metrics.instrument.InstrumentKind

/**
 * Creates an in-memory metric exporter that stores telemetry in memory.
 * This is intended for development/testing rather than production use.
 *
 * [temporality] sets the output temporality as a function of instrument kind, and defaults to
 * cumulative for every kind.
 *
 * [defaultAggregation] optionally sets the default aggregation as a function of instrument kind.
 * Null uses the spec default aggregation.
 *
 * https://opentelemetry.io/docs/specs/otel/metrics/sdk_exporters/in-memory/
 */
@ExperimentalApi
public fun ExportConfigDsl.inMemoryMetricExporter(
    temporality: (InstrumentKind) -> AggregationTemporality = { AggregationTemporality.CUMULATIVE },
    defaultAggregation: ((InstrumentKind) -> Any)? = null,
): InMemoryMetricExporter = InMemoryMetricExporterImpl(temporality, defaultAggregation)

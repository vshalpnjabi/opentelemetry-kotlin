package io.opentelemetry.kotlin.metrics.export

import io.opentelemetry.kotlin.export.MutableShutdownState
import io.opentelemetry.kotlin.metrics.data.AggregationTemporality
import io.opentelemetry.kotlin.metrics.data.MetricData
import io.opentelemetry.kotlin.metrics.instrument.InstrumentKind
import io.opentelemetry.kotlin.threadSafeList

internal class InMemoryMetricExporterImpl(
    private val temporalityFn: (InstrumentKind) -> AggregationTemporality = {
        AggregationTemporality.CUMULATIVE
    },
    override val defaultAggregation: ((InstrumentKind) -> Any)? = null,
) : InMemoryMetricExporter {

    private val impl = threadSafeList<MetricData>()
    private val shutdownState = MutableShutdownState()

    override val exportedMetrics: List<MetricData>
        get() = impl.toList()

    override fun temporality(instrumentKind: InstrumentKind): AggregationTemporality =
        temporalityFn(instrumentKind)

    override fun export(metrics: List<MetricData>): ExportResult =
        shutdownState.ifActiveOrElse(ExportResult.Failure) {
            impl += metrics
            ExportResult.Success
        }

    override fun shutdown(): ExportResult {
        shutdownState.shutdownNow()
        return ExportResult.Success
    }

    override fun reset() {
        impl.clear()
    }
}

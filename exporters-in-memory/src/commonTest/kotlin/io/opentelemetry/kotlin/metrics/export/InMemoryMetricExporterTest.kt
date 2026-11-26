package io.opentelemetry.kotlin.metrics.export

import io.opentelemetry.kotlin.Clock
import io.opentelemetry.kotlin.FakeInstrumentationScopeInfo
import io.opentelemetry.kotlin.InstrumentationScopeInfo
import io.opentelemetry.kotlin.clock.FakeClock
import io.opentelemetry.kotlin.error.NoopSdkErrorHandler
import io.opentelemetry.kotlin.init.ExportConfigDsl
import io.opentelemetry.kotlin.metrics.data.AggregationTemporality
import io.opentelemetry.kotlin.metrics.data.Data
import io.opentelemetry.kotlin.metrics.data.MetricData
import io.opentelemetry.kotlin.metrics.data.PointData
import io.opentelemetry.kotlin.metrics.instrument.InstrumentKind
import io.opentelemetry.kotlin.resource.FakeResource
import io.opentelemetry.kotlin.resource.Resource
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class InMemoryMetricExporterTest {

    private val fakeTelemetry = listOf(FakeMetricData())
    private lateinit var exporter: InMemoryMetricExporter

    @BeforeTest
    fun setUp() {
        exporter = InMemoryMetricExporterImpl()
    }

    @Test
    fun testDefaultTemporalityIsCumulative() {
        assertEquals(
            AggregationTemporality.CUMULATIVE,
            exporter.temporality(InstrumentKind.HISTOGRAM),
        )
        assertNull(exporter.defaultAggregation)
    }

    @Test
    fun testCustomTemporalityFunctionIsRespected() {
        val exporter = InMemoryMetricExporterImpl(
            temporalityFn = { AggregationTemporality.DELTA },
        )
        assertEquals(
            AggregationTemporality.DELTA,
            exporter.temporality(InstrumentKind.HISTOGRAM),
        )
    }

    @Test
    fun testDefaultAggregationIsRespected() {
        val selector: (InstrumentKind) -> Any = { "custom-aggregation" }
        val exporter = InMemoryMetricExporterImpl(defaultAggregation = selector)
        assertEquals(selector, exporter.defaultAggregation)
        assertEquals(
            "custom-aggregation",
            exporter.defaultAggregation?.invoke(InstrumentKind.HISTOGRAM),
        )
    }

    @Test
    fun testSnapshotReturnsExportedMetrics() {
        assertEquals(ExportResult.Success, exporter.export(fakeTelemetry))
        assertEquals(fakeTelemetry, exporter.exportedMetrics)
    }

    @Test
    fun testExportedMetricsAreSnapshots() {
        exporter.export(fakeTelemetry)
        val firstSnapshot = exporter.exportedMetrics

        exporter.export(fakeTelemetry)

        assertEquals(fakeTelemetry, firstSnapshot)
        assertEquals(fakeTelemetry + fakeTelemetry, exporter.exportedMetrics)
    }

    @Test
    fun testResetClearsExportedMetrics() {
        exporter.export(fakeTelemetry)
        exporter.reset()
        assertTrue(exporter.exportedMetrics.isEmpty())
        exporter.export(fakeTelemetry)
        assertEquals(fakeTelemetry, exporter.exportedMetrics)
    }

    @Test
    fun testExporterShutdown() {
        assertEquals(ExportResult.Success, exporter.shutdown())
    }

    @Test
    fun testExportReturnsFailureAfterShutdown() {
        exporter.shutdown()
        val result = exporter.export(fakeTelemetry)
        assertEquals(ExportResult.Failure, result)
        assertTrue(exporter.exportedMetrics.isEmpty())
    }

    @Test
    fun testShutdownReturnsSuccessOnSecondCall() {
        assertEquals(ExportResult.Success, exporter.shutdown())
        assertEquals(ExportResult.Success, exporter.shutdown())
    }

    @Test
    fun testResetDoesNotChangeShutdownState() {
        exporter.shutdown()
        exporter.reset()
        assertEquals(ExportResult.Failure, exporter.export(fakeTelemetry))
        assertTrue(exporter.exportedMetrics.isEmpty())
    }

    @Test
    fun testFactoryDefaults() {
        val exporter = fakeConfig().inMemoryMetricExporter()
        assertEquals(
            AggregationTemporality.CUMULATIVE,
            exporter.temporality(InstrumentKind.HISTOGRAM),
        )
        assertNull(exporter.defaultAggregation)
        assertEquals(ExportResult.Success, exporter.export(fakeTelemetry))
        assertEquals(fakeTelemetry, exporter.exportedMetrics)
    }
}

private fun fakeConfig(): ExportConfigDsl = object : ExportConfigDsl {
    override val clock: Clock = FakeClock()
    override val sdkErrorHandler = NoopSdkErrorHandler
}

private class FakeMetricData(
    override val name: String = "test-metric",
    override val description: String? = "description",
    override val unit: String? = "1",
    override val resource: Resource = FakeResource(),
    override val instrumentationScopeInfo: InstrumentationScopeInfo = FakeInstrumentationScopeInfo(),
) : MetricData {
    override val data: Data<PointData>
        get() = throw UnsupportedOperationException("not needed for exporter snapshot tests")
}

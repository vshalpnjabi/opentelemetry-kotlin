package io.opentelemetry.kotlin.metrics.export

import io.opentelemetry.kotlin.ExperimentalApi

/**
 * Whether a metric export or shutdown operation was successful or not.
 */
@ExperimentalApi
public sealed class ExportResult {

    /**
     * Indicates that the operation was successful.
     */
    public object Success : ExportResult()

    /**
     * Indicates that the operation failed.
     */
    public object Failure : ExportResult()
}

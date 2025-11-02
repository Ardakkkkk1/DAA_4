package graph.common;

/**
 * Common interface for tracking algorithm performance metrics.
 * Provides operation counters and timing functionality.
 */
public class Metrics {
    private long startTime;
    private long endTime;
    private long operationCount;
    private String operationName;

    public Metrics(String operationName) {
        this.operationName = operationName;
        this.operationCount = 0;
    }

    /**
     * Start timing measurement
     */
    public void startTimer() {
        startTime = System.nanoTime();
    }

    /**
     * Stop timing measurement
     */
    public void stopTimer() {
        endTime = System.nanoTime();
    }

    /**
     * Increment operation counter by 1
     */
    public void incrementOperation() {
        operationCount++;
    }

    /**
     * Add multiple operations at once
     */
    public void addOperations(long count) {
        operationCount += count;
    }

    /**
     * Get elapsed time in milliseconds
     */
    public double getElapsedTimeMs() {
        return (endTime - startTime) / 1_000_000.0;
    }

    /**
     * Get total operation count
     */
    public long getOperationCount() {
        return operationCount;
    }

    /**
     * Reset all metrics
     */
    public void reset() {
        startTime = 0;
        endTime = 0;
        operationCount = 0;
    }

    @Override
    public String toString() {
        return String.format("%s: %d operations, %.3f ms",
                operationName, operationCount, getElapsedTimeMs());
    }
}
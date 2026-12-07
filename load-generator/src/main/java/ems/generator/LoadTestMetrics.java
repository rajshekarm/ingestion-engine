package ems.generator;

import java.util.ArrayList;
import java.util.List;

public class LoadTestMetrics {

    private long accepted;
    private long rejected;
    private long unknown;

    private long totalLatencyNanos;

    private final List<Long> latencies = new ArrayList<>();

    private long startTime;
    private long endTime;

    public void start() {
        startTime = System.nanoTime();
    }

    public void stop() {
        endTime = System.nanoTime();
    }

    public void recordLatency(long latencyNanos) {

        // TODO: Store individual latency

        // TODO: Accumulate total latency
    }

    public double calculateThroughput() {
        // TODO: Accepted requests / elapsed seconds
        return 0;
    }

    public double calculateAverageLatency() {
        // TODO: Total latency / recorded requests
        return 0;
    }

    public double calculatePercentile(double percentile) {
        // TODO: Calculate percentile from recorded latencies
        return 0;
    }

    public void printReport() {
        // TODO: Display benchmark results
    }
}
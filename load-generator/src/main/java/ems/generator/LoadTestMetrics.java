package ems.generator;

import ems.common.OrderAcknowledgment;

import java.util.ArrayList;
import java.util.Collections;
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

        if (latencyNanos < 0) {
            throw new IllegalArgumentException(
                    "Latency cannot be negative");
        }

        latencies.add(latencyNanos);
        totalLatencyNanos += latencyNanos;
    }

    public void recordAcknowledgment(
            OrderAcknowledgment.Status status) {

        switch (status) {
            case ACCEPTED -> accepted++;
            case REJECTED -> rejected++;
            case UNKNOWN -> unknown++;
        }
    }

    public long getTotalRequests() {
        return accepted + rejected + unknown;
    }

    public double calculateDuration() {
        return (endTime - startTime) / 1_000_000_000.0;
    }

    public double calculateThroughput() {

        double duration = calculateDuration();

        return duration > 0 ? accepted / duration : 0;
    }

    public double calculateAverageLatency() {

        if (latencies.isEmpty()) {
            return 0;
        }

        return totalLatencyNanos
                / (double) latencies.size()
                / 1_000_000.0;
    }

    public double calculatePercentile(double percentile) {

        if (!Double.isFinite(percentile)
                || percentile <= 0 || percentile > 100) {
            throw new IllegalArgumentException(
                    "Percentile must be between 0 and 100");
        }

        if (latencies.isEmpty()) {
            return 0;
        }

        List<Long> sortedLatencies = new ArrayList<>(latencies);

        Collections.sort(sortedLatencies);

        int index = (int) Math.ceil(
                percentile / 100.0 * sortedLatencies.size()
        ) - 1;

        return sortedLatencies.get(index) / 1_000_000.0;
    }

    public double calculateMinLatency() {

        return latencies.isEmpty() ? 0 :
                Collections.min(latencies) / 1_000_000.0;
    }

    public double calculateMaxLatency() {

        return latencies.isEmpty() ? 0 :
                Collections.max(latencies) / 1_000_000.0;
    }

    public double calculateSuccessRate() {

        long total = getTotalRequests();

        return total == 0 ? 0 :
                accepted * 100.0 / total;
    }

    public void printReport() {

        System.out.println("===== Load Test Results =====");

        System.out.println("Total responses: " + getTotalRequests());
        System.out.println("Accepted: " + accepted);
        System.out.println("Rejected: " + rejected);
        System.out.println("Unknown: " + unknown);

        System.out.printf("Success rate: %.2f%%%n",
                calculateSuccessRate());

        System.out.printf("Duration: %.3f seconds%n",
                calculateDuration());

        System.out.printf("Throughput: %.2f msgs/sec%n",
                calculateThroughput());

        System.out.println("\n===== Latency Statistics =====");

        System.out.printf("Average: %.3f ms%n",
                calculateAverageLatency());

        System.out.printf("Minimum: %.3f ms%n",
                calculateMinLatency());

        System.out.printf("P50: %.3f ms%n",
                calculatePercentile(50));

        System.out.printf("P95: %.3f ms%n",
                calculatePercentile(95));

        System.out.printf("P99: %.3f ms%n",
                calculatePercentile(99));

        System.out.printf("Maximum: %.3f ms%n",
                calculateMaxLatency());
    }
}
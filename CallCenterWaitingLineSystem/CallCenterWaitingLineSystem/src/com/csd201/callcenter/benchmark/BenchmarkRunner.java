package com.csd201.callcenter.benchmark;

import com.csd201.callcenter.comparator.CallPriorityComparator;
import com.csd201.callcenter.model.Call;
import com.csd201.callcenter.model.CallStatus;
import com.csd201.callcenter.model.Caller;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Compares a heap-based priority queue with repeated linear scans.
 */
public class BenchmarkRunner {

    private static final int[] INPUT_SIZES = {100, 500, 1000, 5000, 10000};
    private static final int TRIALS = 5;
    private static final int WARM_UP_RUNS = 2;
    private static final long BASE_SEED = 20260615L;
    private static final Path CSV_PATH = Paths.get("benchmark_results.csv");

    public void runBenchmark() {
        warmUp();
        List<ResultRow> results = new ArrayList<>();

        System.out.printf("%-12s %-26s %-22s%n",
                "Input Size", "PriorityQueue Time (ms)", "Linear Scan Time (ms)");

        for (int inputSize : INPUT_SIZES) {
            double totalPriorityMs = 0.0;
            double totalLinearMs = 0.0;
            for (int trial = 0; trial < TRIALS; trial++) {
                List<Call> datasetForPriority = createDataset(inputSize, BASE_SEED + inputSize + trial);
                List<Call> datasetForLinear = cloneDataset(datasetForPriority);
                totalPriorityMs += measurePriorityQueue(datasetForPriority) / 1_000_000.0;
                totalLinearMs += measureLinearScan(datasetForLinear) / 1_000_000.0;
            }
            double averagePriorityMs = totalPriorityMs / TRIALS;
            double averageLinearMs = totalLinearMs / TRIALS;
            ResultRow row = new ResultRow(inputSize, averagePriorityMs, averageLinearMs);
            results.add(row);
            System.out.printf("%-12d %-26.3f %-22.3f%n",
                    row.getInputSize(), row.getPriorityQueueMs(), row.getLinearScanMs());
        }

        writeCsv(results);
        System.out.println("Benchmark results saved to " + CSV_PATH.toAbsolutePath());
    }

    public static void main(String[] args) {
        new BenchmarkRunner().runBenchmark();
    }

    private void warmUp() {
        for (int i = 0; i < WARM_UP_RUNS; i++) {
            List<Call> dataset = createDataset(200, BASE_SEED + i);
            measurePriorityQueue(dataset);
            measureLinearScan(cloneDataset(dataset));
        }
    }

    private long measurePriorityQueue(List<Call> dataset) {
        long start = System.nanoTime();
        PriorityQueue<Call> queue = new PriorityQueue<>(new CallPriorityComparator());
        queue.addAll(dataset);
        while (!queue.isEmpty()) {
            queue.poll();
        }
        return System.nanoTime() - start;
    }

    private long measureLinearScan(List<Call> dataset) {
        long start = System.nanoTime();
        while (!dataset.isEmpty()) {
            int bestIndex = 0;
            for (int i = 1; i < dataset.size(); i++) {
                if (isHigherPriority(dataset.get(i), dataset.get(bestIndex))) {
                    bestIndex = i;
                }
            }
            dataset.remove(bestIndex);
        }
        return System.nanoTime() - start;
    }

    private boolean isHigherPriority(Call candidate, Call currentBest) {
        if (candidate.getPriorityScore() != currentBest.getPriorityScore()) {
            return candidate.getPriorityScore() > currentBest.getPriorityScore();
        }
        return candidate.getSequenceNumber() < currentBest.getSequenceNumber();
    }

    private List<Call> createDataset(int size, long seed) {
        List<Call> dataset = new ArrayList<>(size);
        Random random = new Random(seed);
        for (int i = 0; i < size; i++) {
            String callerId = "B" + i;
            Caller caller = new Caller(callerId, "Benchmark Caller " + i, random.nextBoolean());
            int callbacks = random.nextInt(6);
            for (int j = 0; j < callbacks; j++) {
                caller.incrementCallbackCount();
            }
            int priorityScore = (caller.isVip() ? 100 : 0) + Math.min(caller.getCallbackCount() * 10, 50);
            dataset.add(new Call("BENCH-" + size + "-" + i, caller, i, i, priorityScore, CallStatus.WAITING));
        }
        return dataset;
    }

    private List<Call> cloneDataset(List<Call> source) {
        List<Call> clone = new ArrayList<>(source.size());
        for (Call call : source) {
            Caller sourceCaller = call.getCaller();
            Caller callerCopy = new Caller(sourceCaller.getCallerId(), sourceCaller.getName(), sourceCaller.isVip());
            for (int i = 0; i < sourceCaller.getCallbackCount(); i++) {
                callerCopy.incrementCallbackCount();
            }
            clone.add(new Call(call.getCallId(), callerCopy, call.getArrivalTime(),
                    call.getSequenceNumber(), call.getPriorityScore(), call.getStatus()));
        }
        return clone;
    }

    private void writeCsv(List<ResultRow> results) {
        List<String> lines = new ArrayList<>();
        lines.add("input_size,priority_queue_ms,linear_scan_ms");
        for (ResultRow row : results) {
            lines.add(row.getInputSize() + "," + row.getPriorityQueueMs() + "," + row.getLinearScanMs());
        }
        try {
            Files.write(CSV_PATH, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write benchmark results CSV.", exception);
        }
    }

    private static final class ResultRow {

        private final int inputSize;
        private final double priorityQueueMs;
        private final double linearScanMs;

        private ResultRow(int inputSize, double priorityQueueMs, double linearScanMs) {
            this.inputSize = inputSize;
            this.priorityQueueMs = priorityQueueMs;
            this.linearScanMs = linearScanMs;
        }

        private int getInputSize() {
            return inputSize;
        }

        private double getPriorityQueueMs() {
            return priorityQueueMs;
        }

        private double getLinearScanMs() {
            return linearScanMs;
        }
    }
}

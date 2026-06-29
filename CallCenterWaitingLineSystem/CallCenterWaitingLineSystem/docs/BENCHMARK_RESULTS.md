# BENCHMARK RESULTS

## Environment

- Java version: `17.0.12` LTS
- CPU: Local development machine

## Input sizes

- 100
- 500
- 1000
- 5000
- 10000

## Number of trials

- 5 trials per input size

## Average result table

```text
Input Size | PriorityQueue Time (ms) | Linear Scan Time (ms)
100        | 0.052                   | 0.238
500        | 0.101                   | 1.207
1000       | 0.200                   | 1.872
5000       | 0.919                   | 17.428
10000      | 1.822                   | 72.265
```

## Theoretical complexity

- PriorityQueue approach: `O(n log n)`
- Repeated linear scan approach: `O(n^2)`

## Observed result

The measured run matched the theoretical expectation. The heap-based approach grew slowly, while the repeated linear scan became much more expensive at `5000` and `10000` elements.

## Interpretation

The benchmark is intended to compare algorithmic trend, not to claim exact absolute performance on all machines.

## Limitations of microbenchmark

- JIT compilation can affect early runs.
- Background processes can influence timing.
- Memory pressure and GC can change observed timings.
- Console output is intentionally excluded from the timed section.

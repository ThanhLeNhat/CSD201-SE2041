# ALGORITHM NOTES

## Why `ArrayDeque` instead of `LinkedList` for `Queue`

`ArrayDeque` is the preferred general-purpose queue in modern Java because it avoids per-node allocation overhead and usually provides better cache locality than `LinkedList`.

## Why `PriorityQueue` instead of `ArrayList` plus linear scan

`PriorityQueue` gives `O(log n)` insertion and removal for the highest-priority item. Repeated linear scans require `O(n)` selection each time and degrade to `O(n^2)` for draining the full structure.

## Why `HashMap` for repeat caller detection

The system needs fast caller lookup by `callerId`. `HashMap` gives average `O(1)` lookup and update, which is appropriate for this classification step.

## Why `ArrayList` for history

History records are append-only in this project. `ArrayList` gives amortized `O(1)` append and compact storage.

## Why `sequenceNumber` is necessary

Java's `PriorityQueue` is not stable. When two calls have the same score, the system still needs deterministic service order. `sequenceNumber` is the explicit tie-breaker.

## Why `priorityScore` must not change while a call is in `PriorityQueue`

If the score changes after insertion, the heap property becomes invalid because the queue will not automatically reorder that element. The project avoids this by making `priorityScore` immutable.

## Why equal priorities do not make `PriorityQueue` become `O(n)`

Equal keys do not change heap asymptotic complexity. Insert and remove still perform heap operations bounded by `O(log n)`.

## FIFO queue vs priority queue

FIFO serves callers strictly by arrival order. A priority queue serves the most important call first, regardless of arrival order, unless priorities tie and `sequenceNumber` resolves the tie.

## Starvation problem

If high-priority traffic keeps arriving, regular callers may wait for a very long time. This is a classic starvation tradeoff in priority scheduling.

## Aging and service quota

Aging gradually increases the priority of long-waiting calls to reduce starvation. A service quota is another rule such as "serve at most N priority calls in a row before serving one regular call."

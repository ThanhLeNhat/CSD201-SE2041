# CALL CENTER WAITING LINE SYSTEM

## 1. Project overview

This project is a Java 17 console application for managing waiting calls in a call center. It combines FIFO handling for standard callers with priority handling for VIP callers and repeat callers.

## 2. Project objectives

- Receive and classify incoming calls
- Track caller history in memory
- Prioritize VIP and repeat callers
- Serve calls in the correct order
- Record completed-call history
- Provide automated tests and a performance benchmark

## 3. Technologies

- Java 17
- Java Standard Library only
- `Queue<Call>` with `ArrayDeque`
- `PriorityQueue<Call>`
- `HashMap<String, Caller>`
- `ArrayList<CallRecord>`
- Console I/O with `Scanner`

## 4. Folder structure

```text
CallCenterWaitingLineSystem/
├── src/com/csd201/callcenter/
│   ├── CallCenterWaitingLineSystem.java
│   ├── Main.java
│   ├── benchmark/BenchmarkRunner.java
│   ├── comparator/CallPriorityComparator.java
│   ├── model/Call.java
│   ├── model/CallRecord.java
│   ├── model/CallStatus.java
│   ├── model/Caller.java
│   ├── service/CallCenter.java
│   ├── test/CallCenterTestRunner.java
│   └── ui/ConsoleUI.java
├── docs/
│   ├── ALGORITHM_NOTES.md
│   ├── BENCHMARK_RESULTS.md
│   └── TEST_CASES.md
├── benchmark_results.csv
├── build.xml
├── manifest.mf
└── nbproject/
```

## 5. Data structures used

- `ArrayDeque` for standard FIFO waiting calls
- `PriorityQueue` for important calls
- `HashMap` for average `O(1)` caller lookup
- `ArrayList` for append-friendly history

## 6. Priority calculation

```text
vipScore = caller.isVip() ? 100 : 0
callbackScore = min(callbackCount * 10, 50)
priorityScore = vipScore + callbackScore
```

## 7. Queue selection rule

- `priorityScore > 0` goes to `priorityQueue`
- `priorityScore == 0` goes to `standardQueue`
- The system always checks `priorityQueue` first

## 8. Tie-breaking rule

If two calls have the same `priorityScore`, the smaller `sequenceNumber` is served first.

## 9. Time complexity table

```text
Operation                      Complexity
------------------------------------------------
Caller lookup                  O(1) average
Standard queue offer           O(1)
Standard queue poll            O(1)
Priority queue offer           O(log p)
Priority queue poll            O(log p)
Priority queue peek            O(1)
History append                 O(1) amortized
View all waiting calls         O(p log p + s)
Search history                 O(h)
```

- `p` = number of priority calls
- `s` = number of standard calls
- `h` = number of history records

## 10. How to compile

Using `javac`:

```powershell
New-Item -ItemType Directory -Force build\classes | Out-Null
javac --release 17 -d build\classes (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
```

Using NetBeans/Ant:

```powershell
ant clean compile
```

## 11. How to run

```powershell
java -cp build\classes com.csd201.callcenter.CallCenterWaitingLineSystem
```

## 12. How to run tests

```powershell
java -cp build\classes com.csd201.callcenter.test.CallCenterTestRunner
```

## 13. How to run benchmark

```powershell
java -cp build\classes com.csd201.callcenter.benchmark.BenchmarkRunner
```

## 14. Example input/output

Example flow:

```text
1. Receive incoming call
Caller ID: C002
Caller Name: Bob
VIP: Y
Generated Call ID: CALL-...
Priority Score: 100
Assigned Queue: priorityQueue
Status: WAITING
```

## 15. Known limitations

- Continuous VIP traffic may starve regular callers.
- The current version does not implement aging.
- The current version simulates one operator.
- Data is stored only in memory.
- Existing queued calls do not automatically change priority when caller information changes.

## 16. Future improvements

- Aging mechanism
- Priority quota
- Multiple operators
- Persistence
- GUI
- Reporting dashboard

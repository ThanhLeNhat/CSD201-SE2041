# TEST CASES

| Test ID | Purpose | Input | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| TC01 | First regular caller goes to standard queue | `receiveCall("C001","Alice",false)` | Score `0`, standard queue size `1` | Matched | PASS |
| TC02 | VIP caller goes to priority queue | `receiveCall("C002","Bob",true)` | Score `100`, priority queue size `1` | Matched | PASS |
| TC03 | Repeat caller gets priority | `C001` calls twice | Second call score `10`, enters priority queue | Matched | PASS |
| TC04 | VIP served before regular | Regular then VIP | VIP served first | Matched | PASS |
| TC05 | Regular calls preserve FIFO | Two regular calls | First regular call served first | Matched | PASS |
| TC06 | Equal priority uses sequence number | Two VIP calls | Earlier sequence served first | Matched | PASS |
| TC07 | Empty serve returns null | No waiting calls | `null` | Matched | PASS |
| TC08 | Blank caller ID rejected | Blank `callerId` | `IllegalArgumentException` | Matched | PASS |
| TC09 | Blank caller name rejected | Blank `callerName` | `IllegalArgumentException` | Matched | PASS |
| TC10 | Callback score capped at fifty | Same caller repeats many times | Max callback contribution `50` | Matched | PASS |
| TC11 | Complete call creates history record | Serve then complete a call | History size increases | Matched | PASS |
| TC12 | Complete call updates status | Complete active call | Status becomes `COMPLETED` | Matched | PASS |
| TC13 | Waiting snapshot does not modify queues | View waiting list | Queue sizes unchanged | Matched | PASS |
| TC14 | Existing caller can become VIP | Caller later marked VIP | Caller VIP flag becomes `true` | Matched | PASS |
| TC15 | Multiple calls from same caller are independent | Same caller places two calls | Different objects and IDs | Matched | PASS |
| TC16 | History getter is defensive | Try modifying returned list | Modification rejected | Matched | PASS |
| TC17 | Priority score is immutable | Earlier priority call remains unchanged | Score does not retroactively change | Matched | PASS |
| TC18 | Call duration is correct | `start=100`, `end=180` | Duration `80` | Matched | PASS |

# Section 4 – Threads, Synchronisation and Invocation Cost
## 4.1 Thread-safety defects in the supplied code
| Defect | Effect | Fix |
|---|---|---|
| HashMap marks accessed without synchronisation | Race/corruption | Use ConcurrentHashMap |
| submitted read-modify-write not atomic | Lost updates | Use AtomicInteger or remove counter |
| submitMark not synchronised | Concurrent writes unsafe | Use concurrent map and atomic operations |
| publishMarks holds server lock during remote callback | Deadlock | Copy listener list, release lock, callback via pool |
| No validation of mark | Invalid marks stored | Reject <0 or >100 |
| No request ID | Retry can apply twice | Store processed request IDs |
## 4.2 Find the deadlock
1. publishMarks is synchronized, so the server thread holds the GradeServiceImpl monitor.
2. It calls l.markPublished(unit), a remote callback, while still holding the monitor.
3. Student's markPublished() calls getMark() on the same server.
4. getMark is also synchronized, so the callback thread waits for the same monitor.
5. The server thread waits for the callback to return; the callback waits for the lock → deadlock.
Fix: never hold a lock during a remote callback. Copy the listener list under lock, release it, then call callbacks from a separate thread pool.
```java
List<ListenerEntry> snapshot = new ArrayList<>(listeners.values());
for (ListenerEntry e : snapshot) {
    executor.execute(() -> {
        try { e.listener.markPublished(unitCode); }
        catch (RemoteException ex) { listeners.remove(e.studentId, e); }
    });
}
```
## 4.3 Calculate throughput
Each request: 4 ms CPU + 6 ms disk wait = 10 ms total.
(i) One thread: 1 / 0.010 = 100 requests/s
(ii) Enough kernel threads to keep CPU busy: (4 + 6) / 4 = 2.5 → 3 threads; CPU-limited throughput: 1 / 0.004 = 250 requests/s
(iii) User-level threads where one disk read blocks the whole process: Only one thread runs; a blocking disk read blocks the process: 1 / 0.010 = 100 requests/s
Adding more threads beyond (ii) does not help because the CPU is already saturated; extra threads only add context switching and queueing.
## 4.4 Calculate call cost
One call: 0.2 + 0.3 + 0.4 + 1.0 + 0.1 = 2.0 ms
Sequential 3 calls: 3 × 2.0 = 6.0 ms
Concurrent 3 calls with parallel server: max(2.0, 2.0, 2.0) = 2.0 ms
LRPC between two processes on the same machine removes/reduces copying, network transport, and much of the context-switch/acknowledgement cost; it does not remove application validation or service logic.
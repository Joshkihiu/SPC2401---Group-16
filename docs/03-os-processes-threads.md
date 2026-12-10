# Section 3 – OS Types, Processes and Threads

## 3.1 Name the transparency

| Problem report | Transparency violated | Fix |
|---|---|---|
| Admin moved GradeService; clients broke because host was hard-coded | Location transparency | Use RMI registry/name service instead of hard-coded host |
| Client must catch error and switch to backup by hand | Failure transparency | Automatic retry/failover to replica |
| Two lecturers' updates overwrote each other | Concurrency transparency | Locking, transactions or version checks |
| Clients call different methods for cached and server marks | Access transparency | Same getMark interface hides cache |
| Replica reads show old values after update | Consistency/replication transparency | Quorum / read-your-writes consistency |

## 3.2 Choose the OS type

| Requirement | Network OS | Distributed OS | Multiprocessor OS |
|---|---|---|---|
| Hides where GradeService runs | Poor | Good | Partial |
| Each campus server stays autonomous | Good | Partial | Poor |
| Scales to 20,000 students | Good | Good | Partial |
| Survives one node failing | Partial | Good | Poor |

Choice: Network OS.

KYU already has three autonomous Linux servers, so a network OS fits the deployment and keeps each server independent. RMI adds location and access transparency without replacing Linux. Failure transparency is weaker, but retries, leases and a registry mitigate it.

## 3.3 Choose the thread architecture

Choice: worker pool.

Load: 2,000 students × 10 ms = 20,000 ms of work. With 20 workers this is about 1 s; lecturers' occasional submissions are also handled without creating 2,000 threads. Drawback: burst load can fill the queue; mitigation is a bounded queue, backpressure and monitoring.

## 3.4 Thread or process for the notifier?

| Factor | Thread inside server process | Separate process |
|---|---|---|
| Address space | Shared with server | Separate |
| Creation cost | Low | Higher |
| Context-switch cost | Low | Higher |
| Effect of a crash | Can kill server | Notifier survives server crash |

Decision: run the notifier as a thread pool inside the server process for low overhead and shared listener state. Isolate callbacks with try/catch and timeouts; use a separate process only if stronger crash isolation is required.
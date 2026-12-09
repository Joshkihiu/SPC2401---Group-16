# Section 6 – Implementation
## Class diagram (text)
```
GradeService (Remote)            StudentListener (Remote)
   |  submitMark()                    |  markPublished()
   |  getMark()                       |
   |  publishMarks()                  |
   |  subscribe()                     |
   |  unsubscribe()                   |
   v                                 v
GradeServiceImpl <--- NotificationRegistry ---> StudentListenerImpl
   |  marks: ConcurrentHashMap        |  listeners: ConcurrentHashMap
   |  processedRequests               |  pool: ExecutorService
   |  notifier                         |
```
## RMI design
- Registry binds "GradeService" on the configured registry port.
- Clients use System properties registry.host and registry.port; no hard-coded host.
- submitMark uses a request ID to make retries at-most-once.
- publishMarks takes a snapshot of listeners and calls callbacks from a pool, never holding a lock.
- Student listeners are leased for 5 minutes and renewed every 2 minutes.
## Build and run
See README.md.
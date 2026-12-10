package kyu.grade.server;
import kyu.grade.common.StudentListener;
import java.rmi.RemoteException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class NotificationRegistry {
    public static final long LEASE_MS = 5L * 60L * 1000L;
    private final ConcurrentHashMap<String, Entry> listeners = new ConcurrentHashMap<>();
    private final ExecutorService pool;
    public NotificationRegistry(int workers) { this.pool = Executors.newFixedThreadPool(workers); }
    public void subscribe(String studentId, StudentListener listener) {
        if (listener == null) throw new IllegalArgumentException("listener is null");
        listeners.put(studentId, new Entry(listener, System.currentTimeMillis() + LEASE_MS));
    }
    public void renew(String studentId) {
        Entry e = listeners.get(studentId);
        if (e != null) listeners.put(studentId, new Entry(e.listener, System.currentTimeMillis() + LEASE_MS));
    }
    public void unsubscribe(String studentId) { listeners.remove(studentId); }
    public void publish(String unitCode) {
        long now = System.currentTimeMillis();
        List<Map.Entry<String, Entry>> snapshot = new ArrayList<>(listeners.entrySet());
        for (Map.Entry<String, Entry> me : snapshot) {
            String sid = me.getKey(); Entry e = me.getValue();
            if (e.expiresAt < now) { listeners.remove(sid, e); log("lease expired, removed " + sid); continue; }
            pool.execute(() -> {
                try { e.listener.markPublished(unitCode); }
                catch (RemoteException ex) { listeners.remove(sid, e); log("unreachable listener removed: " + sid); }
            });
        }
    }
    public void shutdown() { pool.shutdownNow(); }
    private static void log(String msg) { System.out.printf("%s NOTIFY %s%n", Instant.now(), msg); }
    private static final class Entry {
        final StudentListener listener; final long expiresAt;
        Entry(StudentListener listener, long expiresAt) { this.listener = listener; this.expiresAt = expiresAt; }
    }
}

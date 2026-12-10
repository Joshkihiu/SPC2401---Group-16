package kyu.grade.client;
import kyu.grade.common.GradeService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
public class StudentClient {
    public static void main(String[] args) throws Exception {
        String studentId = args.length > 0 ? args[0] : "KYU001";
        GradeService service = ClientSupport.lookup();
        StudentListenerImpl listener = new StudentListenerImpl(studentId);
        service.subscribe(studentId, listener);
        ScheduledExecutorService renewer = Executors.newSingleThreadScheduledExecutor();
        renewer.scheduleAtFixedRate(() -> {
            try { ClientSupport.lookup().renewSubscription(studentId); }
            catch (Exception e) { System.err.println("renew failed: " + e.getMessage()); }
        }, 2, 2, TimeUnit.MINUTES);
        System.out.println("Subscribed " + studentId + ". Press Ctrl+C to stop.");
        Thread.currentThread().join();
    }
}
s
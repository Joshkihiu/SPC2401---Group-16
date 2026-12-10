package kyu.grade.client;
import kyu.grade.common.GradeService;
import kyu.grade.common.StudentListener;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
public class StudentListenerImpl extends UnicastRemoteObject implements StudentListener {
    private final String studentId;
    public StudentListenerImpl(String studentId) throws RemoteException { super(); this.studentId = studentId; }
    @Override public void markPublished(String unitCode) throws RemoteException {
        try {
            GradeService service = ClientSupport.lookup();
            int mark = service.getMark(studentId, unitCode);
            System.out.println("NOTIFIED student=" + studentId + " unit=" + unitCode + " mark=" + mark);
        } catch (Exception e) { throw new RemoteException("callback failed", e); }
    }
}

package kyu.grade.client;
import kyu.grade.common.GradeService;
import java.rmi.Naming;
public final class ClientSupport {
    private ClientSupport() {}
    public static GradeService lookup() throws Exception {
        String host = System.getProperty("registry.host", "localhost");
        int port = Integer.parseInt(System.getProperty("registry.port", "1099"));
        String url = "rmi://" + host + ":" + port + "/" + GradeService.SERVICE_NAME;
        return (GradeService) Naming.lookup(url);
    }
}
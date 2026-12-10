package kyu.grade.server;

import kyu.grade.common.StudentListener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class GradeServiceImplTest {

    static class TestListener extends UnicastRemoteObject implements StudentListener {
        final CountDownLatch latch = new CountDownLatch(1);
        TestListener() throws RemoteException { super(); }
        @Override public void markPublished(String unitCode) { latch.countDown(); }
    }

    private GradeServiceImpl service;

    @BeforeEach void setUp() throws RemoteException { service = new GradeServiceImpl(4); }

    @AfterEach void tearDown() { service.shutdown(); }

    @Test void storesAndReadsMark() throws RemoteException {
        service.submitMark("KYU001", "SPC2401", 78);
        assertEquals(78, service.getMark("KYU001", "SPC2401"));
    }

    @Test void unknownStudentReturnsMinusOne() throws RemoteException {
        assertEquals(-1, service.getMark("NOPE", "SPC2401"));
    }

    @Test void rejectsInvalidMark() {
        assertThrows(RemoteException.class, () -> service.submitMark("KYU001", "SPC2401", 150));
    }

    @Test void duplicateRequestIdAppliesOnce() throws RemoteException {
        service.submitMark("req-1", "KYU001", "SPC2401", 78);
        service.submitMark("req-1", "KYU001", "SPC2401", 90);
        assertEquals(78, service.getMark("KYU001", "SPC2401"));
    }

    @Test void callbackReceivesPublish() throws Exception {
        TestListener listener = new TestListener();
        service.subscribe("KYU001", listener);
        service.publishMarks("SPC2401");
        assertTrue(listener.latch.await(2, TimeUnit.SECONDS));
    }
}
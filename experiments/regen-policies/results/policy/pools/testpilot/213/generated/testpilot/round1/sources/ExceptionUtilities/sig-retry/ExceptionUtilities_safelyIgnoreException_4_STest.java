package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_STest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // 1. Passing null must not throw any exception.
        // Cast to Throwable to disambiguate the overloaded method.
        ExceptionUtilities.safelyIgnoreException((Throwable) null);

        // 2. Passing a generic checked exception must not set the interrupt flag.
        Thread genericExceptionThread = new Thread(() -> {
            ExceptionUtilities.safelyIgnoreException(new Exception("generic"));
            assertFalse("Thread should not be interrupted for generic Exception",
                    Thread.currentThread().isInterrupted());
        });
        genericExceptionThread.start();
        genericExceptionThread.join();

        // 3. Passing a RuntimeException must also not set the interrupt flag.
        Thread runtimeExceptionThread = new Thread(() -> {
            ExceptionUtilities.safelyIgnoreException(new RuntimeException("runtime"));
            assertFalse("Thread should not be interrupted for RuntimeException",
                    Thread.currentThread().isInterrupted());
        });
        runtimeExceptionThread.start();
        runtimeExceptionThread.join();

        // 4. Passing an InterruptedException must set the thread's interrupt flag.
        Thread interruptedExceptionThread = new Thread(() -> {
            ExceptionUtilities.safelyIgnoreException(new InterruptedException("interrupt"));
            assertTrue("Thread should be interrupted after handling InterruptedException",
                    Thread.currentThread().isInterrupted());
        });
        interruptedExceptionThread.start();
        interruptedExceptionThread.join();
    }
}

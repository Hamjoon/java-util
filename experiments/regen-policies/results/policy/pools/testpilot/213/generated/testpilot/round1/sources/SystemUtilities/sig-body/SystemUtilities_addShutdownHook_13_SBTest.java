package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SystemUtilities_addShutdownHook_13_SBTest {

    @Test
    public void testAddShutdownHook() {
        // Arrange: mock Runtime and the Runnable hook
        Runtime mockRuntime = mock(Runtime.class);
        Runnable mockHook = mock(Runnable.class);

        // Capture the Thread that SystemUtilities adds as a shutdown hook
        ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);

        // Mock the static Runtime.getRuntime() call to return our mockRuntime
        try (MockedStatic<Runtime> runtimeMockedStatic = Mockito.mockStatic(Runtime.class)) {
            runtimeMockedStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);

            // Act: invoke the method under test
            SystemUtilities.addShutdownHook(mockHook);

            // Assert: verify that Runtime.addShutdownHook was called exactly once with a Thread
            verify(mockRuntime, times(1)).addShutdownHook(threadCaptor.capture());

            Thread shutdownThread = threadCaptor.getValue();
            assertNotNull("Shutdown hook thread should not be null", shutdownThread);

            // The thread should be a daemon (optional, but typical for shutdown hooks)
            // Not required by the implementation, so we just ensure it can run.

            // Execute the thread's run method to simulate JVM shutdown
            shutdownThread.run();

            // Verify that the provided hook's run method was invoked
            verify(mockHook, times(1)).run();
        }
    }
}

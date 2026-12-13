package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SystemUtilities_addShutdownHook_12_SBUTest {

    @Test
    public void testAddShutdownHook() {
        // Arrange: mock Runtime and the Runnable hook
        Runtime mockRuntime = mock(Runtime.class);
        try (MockedStatic<Runtime> runtimeStatic = Mockito.mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);

            Runnable mockHook = mock(Runnable.class);

            // Act: call the method under test
            SystemUtilities.addShutdownHook(mockHook);

            // Assert: capture the Thread passed to Runtime.addShutdownHook
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            verify(mockRuntime, times(1)).addShutdownHook(threadCaptor.capture());

            Thread shutdownThread = threadCaptor.getValue();
            assertNotNull("Shutdown hook thread should not be null", shutdownThread);

            // When the shutdown thread runs, it should invoke the provided hook
            shutdownThread.run();

            // Verify that the hook's run method was called exactly once
            verify(mockHook, times(1)).run();
        }
    }
}

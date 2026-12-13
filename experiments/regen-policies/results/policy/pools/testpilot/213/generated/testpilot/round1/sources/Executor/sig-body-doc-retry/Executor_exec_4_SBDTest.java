package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.IOException;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 */
public class Executor_exec_4_SBDTest {

    @Test
    public void testExec_returnsMinusOneWhenRuntimeExecThrowsException() throws IOException {
        // Arrange: mock Runtime.getRuntime() to return a Runtime whose exec throws an IOException
        Runtime mockedRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> runtimeStatic = Mockito.mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockedRuntime);
            Mockito.when(mockedRuntime.exec(Mockito.any(String[].class), Mockito.any(String[].class)))
                   .thenThrow(new IOException("simulated failure"));

            Executor executor = new Executor();

            // Act: invoke exec – it should catch the exception and return -1
            int exitCode = executor.exec(new String[]{"dummyCommand"}, null);

            // Assert: verify the contract for error handling
            assertEquals("Executor.exec should return -1 when Runtime.exec throws an exception", -1, exitCode);
        }
    }
}

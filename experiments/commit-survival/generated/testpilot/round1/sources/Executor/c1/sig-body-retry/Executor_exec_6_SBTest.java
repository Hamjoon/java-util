package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test verifies the error‑handling path when {@link Runtime#exec(String[], String[], File)}
 * throws an exception. In that case the method should return {@code -1} and write an
 * error message to {@code System.err}.
 */
public class Executor_exec_6_SBTest {

    @Test
    public void testExec() throws Exception {
        // Arrange – command that will never be executed (we will force an exception)
        String[] cmdArray = new String[]{"nonexistentCommand"};
        String[] envp = null;
        File dir = null;

        // Mock a Runtime that throws an IOException when exec is called
        Runtime mockedRuntime = Mockito.mock(Runtime.class);
        Mockito.when(mockedRuntime.exec(Mockito.eq(cmdArray), Mockito.eq(envp), Mockito.eq(dir)))
               .thenThrow(new IOException("forced failure"));

        // Mock the static Runtime.getRuntime() call to return our mocked Runtime
        try (MockedStatic<Runtime> runtimeStatic = Mockito.mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockedRuntime);

            // Capture System.err output
            PrintStream originalErr = System.err;
            ByteArrayOutputStream errContent = new ByteArrayOutputStream();
            System.setErr(new PrintStream(errContent));

            try {
                // Act – invoke the method under test
                Executor executor = new Executor();
                int result = executor.exec(cmdArray, envp, dir);

                // Assert – the method should return -1 on failure
                assertEquals("Executor.exec should return -1 when Runtime.exec throws", -1, result);

                // The error message should contain the static text and the command that was attempted
                String errOutput = errContent.toString();
                assertTrue("Error output should contain the static prefix",
                        errOutput.contains("Error occurred executing command:"));
                // Since cmdArrayToString is private, just verify that the command itself appears in the output
                assertTrue("Error output should contain the command that was attempted",
                        errOutput.contains("nonexistentCommand"));
            } finally {
                // Restore original System.err
                System.setErr(originalErr);
            }
        }
    }
}

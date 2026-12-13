package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Fixed test for {@link Executor#exec(String[], String[])}.
 *
 * The original test passed a {@code null} command array which caused a
 * {@code NullPointerException} before the method could handle the error.
 * Instead we pass a command that is guaranteed to fail (an unknown executable)
 * so that {@code Executor.exec} can exercise its error‑handling path,
 * return {@code -1}, and write an appropriate message to {@code System.err}.
 */
public class Executor_exec_4_SBTest {

    @Test
    public void testExec() {
        // Arrange: use a command that does not exist to force an execution error.
        String[] cmd = new String[] { "thisCommandDoesNotExist12345" };
        String[] env = null;
        Executor executor = new Executor();

        // Capture System.err output
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        try {
            // Act: invoke the method under test
            int result = executor.exec(cmd, env);

            // Assert: the method should return -1 on error
            assertEquals(-1, result);

            // Assert: an appropriate error message should have been printed to System.err
            String errOutput = errContent.toString();
            assertThat(errOutput, Matchers.containsString("Error occurred executing command"));
        } finally {
            // Restore original System.err
            System.setErr(originalErr);
        }
    }
}

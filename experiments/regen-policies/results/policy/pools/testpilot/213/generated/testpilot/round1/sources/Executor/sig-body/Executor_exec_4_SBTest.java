package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Executor_exec_4_SBTest {

    @Test
    public void testExec() {
        // Arrange: prepare a null command array to force an exception inside Executor.exec
        String[] cmd = null;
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

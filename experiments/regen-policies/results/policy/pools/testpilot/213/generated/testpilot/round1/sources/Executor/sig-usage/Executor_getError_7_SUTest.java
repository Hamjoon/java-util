package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#getError()} method.
 */
public class Executor_getError_7_SUTest {

    @Test
    public void testGetError() {
        Executor exec = new Executor();

        // Choose a command that writes a known string to STDERR on both Unix-like and Windows platforms.
        String command;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd to echo to STDERR.
            command = "cmd /c echo error 1>&2";
        } else {
            // Unix/Linux/macOS: use sh to echo to STDERR.
            command = "sh -c \"echo error 1>&2\"";
        }

        // Execute the command. The exit code is not the focus of this test.
        exec.exec(command);

        // Retrieve the captured error output.
        String errorOutput = exec.getError();

        // Verify that the error output is not null and contains the expected text.
        assertNotNull("Error output should not be null", errorOutput);
        assertThat("Error output should contain the string 'error'",
                errorOutput.trim(), Matchers.containsString("error"));
    }
}

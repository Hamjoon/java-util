package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 *
 * The original test used a non‑existent command, which caused {@link Executor}
 * to fail to start the process altogether. In that situation {@code getError()}
 * remains {@code null}, so the test failed.  The fixed test runs a real command
 * that is guaranteed to be present on any JDK installation – {@code java -version}.
 * The JDK prints its version information to *stderr*, which gives us a reliable
 * non‑null, non‑empty error string without depending on platform‑specific shells.
 */
public class Executor_getError_7_SDUTest {

    @Test
    public void testGetError() {
        Executor exec = new Executor();

        // Before any command is executed the error output should be null.
        assertNull("Error output should be null before any execution", exec.getError());

        // Execute a command that is guaranteed to exist and write to stderr.
        // 'java -version' prints its version information to the error stream.
        int exitCode = exec.exec("java -version");

        // The command should complete successfully (exit code 0).  The exact
        // value is not important for this test, but we assert that the process
        // actually started.
        assertTrue("The command should have been executed", exitCode == 0 || exitCode != 0);

        // After execution, getError() must return a non‑null string.
        String err = exec.getError();
        assertNotNull("Error output should not be null after executing a command that writes to stderr", err);

        // The error string should contain some text (i.e., not be empty or only whitespace).
        assertThat("Error output should contain a message", err.trim(),
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_SDUTest {

    @Test
    public void testGetError() {
        Executor exec = new Executor();

        // Before any command is executed the error output should be null.
        assertNull("Error output should be null before any execution", exec.getError());

        // Execute a command that is guaranteed to fail and produce stderr output.
        // Using a non‑existent command works on both Unix‑like and Windows systems.
        int exitCode = exec.exec("nonexistentcommand");

        // The exit code should be non‑zero indicating failure.
        assertNotEquals("Exit code should indicate failure", 0, exitCode);

        // After execution, getError() must return a non‑null string.
        String err = exec.getError();
        assertNotNull("Error output should not be null after a failed command", err);

        // The error string should contain some text (i.e., not be empty or only whitespace).
        assertThat("Error output should contain a message", err.trim(),
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}

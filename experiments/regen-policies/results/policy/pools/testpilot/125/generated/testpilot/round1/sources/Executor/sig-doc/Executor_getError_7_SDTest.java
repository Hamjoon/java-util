package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() throws Exception {
        Executor executor = new Executor();

        // Before any command is executed the error output should be null.
        assertNull("Error output should be null before any execution", executor.getError());

        // Choose a command that is guaranteed to write something to stderr.
        // The command differs between Windows and Unix‑like platforms.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: 'dir' on a non‑existent file writes an error to stderr.
            command = "cmd /c dir nonexistentfile";
        } else {
            // Unix/Linux/macOS: 'ls' on a non‑existent path writes an error to stderr.
            command = "ls /nonexistentpath";
        }

        // Execute the command. The exact exit code is not important for this test.
        executor.exec(command);

        // After execution the error output should be non‑null and contain text.
        String error = executor.getError();
        assertNotNull("Error output should not be null after execution", error);
        // Trim to ignore leading/trailing whitespace that may differ across platforms.
        assertThat("Error output should contain some text", error.trim(),
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}

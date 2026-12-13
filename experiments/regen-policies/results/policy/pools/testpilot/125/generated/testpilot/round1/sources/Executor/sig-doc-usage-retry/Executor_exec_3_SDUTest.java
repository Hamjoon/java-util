package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String, String[])}.
 */
public class Executor_exec_3_SDUTest {

    @Test
    public void testExec_invalidCommand_returnsMinusOne() {
        // Arrange: create an Executor instance.
        Executor executor = new Executor();

        // Act: try to execute a command that does not exist.
        // The command name is deliberately nonsense to guarantee that the OS cannot start it.
        int exitCode = executor.exec("nonexistentcommand_xyz_12345", null);

        // Assert: the method should return -1 to indicate a start‑up failure.
        assertEquals("Executor should return -1 for a command that cannot be started", -1, exitCode);

        // The standard output should be empty (nothing could be produced).
        assertThat("Standard output should be empty when the command fails to start",
                executor.getOut(), Matchers.isEmptyOrNullString());

        // The error stream may be null or empty depending on the implementation.
        assertThat("Error output should be empty or null when the command fails to start",
                executor.getError(), Matchers.isEmptyOrNullString());
    }
}

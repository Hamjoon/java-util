package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Executor#exec(String, String[])}.
 */
public class Executor_exec_3_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. A valid command should return a non‑negative exit code (normally 0).
        // Use a command that is available on most JVM hosts: the Java launcher itself.
        // The command prints the version and exits with status 0.
        int okResult = executor.exec("java -version", null);
        // The method returns -1 only on error, so any value >= 0 indicates success.
        assertThat("exec should succeed for a valid command", okResult, Matchers.greaterThanOrEqualTo(0));

        // 2. An invalid command should cause an exception inside exec and therefore return -1.
        // The command name is deliberately nonsense.
        int failResult = executor.exec("this_command_does_not_exist_12345", null);
        assertEquals("exec should return -1 when the command cannot be started", -1, failResult);
    }
}

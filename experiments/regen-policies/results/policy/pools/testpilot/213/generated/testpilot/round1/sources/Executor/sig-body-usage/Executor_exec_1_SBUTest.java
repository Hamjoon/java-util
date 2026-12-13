package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String)}.
 */
public class Executor_exec_1_SBUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // --- happy path: a simple command that should succeed on *nix systems ---
        int exitCode = exec.exec("echo hello");
        assertEquals("The command should exit with code 0", 0, exitCode);

        String out = exec.getOut();
        // trim because echo adds a newline
        assertThat("Standard output should contain the echoed text", out.trim(),
                Matchers.equalTo("hello"));

        String err = exec.getError();
        assertTrue("Standard error should be empty for a successful command", err.isEmpty());

        // --- error path: an invalid command should be caught and return -1 ---
        int badExitCode = exec.exec("nonexistentcommand12345");
        assertEquals("An invalid command should result in -1", -1, badExitCode);
        // No further assertions on output/error are required; the method already
        // prints the stack trace to System.err and returns -1.
    }
}

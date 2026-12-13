package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Executor#exec(String)} method.
 */
public class Executor_exec_1_SUTest {

    @Test
    public void testExec() {
        // Choose a command that works on both Unix-like systems and Windows.
        String os = System.getProperty("os.name").toLowerCase();
        String command = os.contains("win") ? "cmd /c echo test" : "echo test";

        Executor exec = new Executor();
        int exitCode = exec.exec(command);
        String out = exec.getOut();
        String err = exec.getError();

        // The command should succeed.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The standard output should contain the word "test".
        assertThat("Standard output should contain the echoed text", out, Matchers.containsString("test"));

        // There should be no error output.
        assertTrue("Standard error should be empty or null", err == null || err.isEmpty());
    }
}

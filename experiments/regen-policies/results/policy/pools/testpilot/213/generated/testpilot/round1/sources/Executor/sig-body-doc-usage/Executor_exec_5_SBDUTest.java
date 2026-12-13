package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 */
public class Executor_exec_5_SBDUTest {

    @Test
    public void testExec() {
        // Arrange: build a simple command that prints a known token.
        // Use OS‑specific syntax because "echo" behaves differently on Windows.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows needs to be executed via cmd.exe
            command = "cmd /c echo JUNIT_TEST_TOKEN";
        } else {
            // Unix‑like shells understand plain echo
            command = "echo JUNIT_TEST_TOKEN";
        }

        Executor exec = new Executor();

        // Act: execute the command with no extra environment and no working directory.
        int exitCode = exec.exec(command, null, null);

        // Assert: the process should finish successfully and the output should contain the token.
        assertEquals("Process should exit with code 0", 0, exitCode);

        String out = exec.getOut();
        assertNotNull("Standard output should not be null", out);
        // Trim because echo adds a line‑separator at the end.
        assertThat("Standard output should contain the token", out.trim(), org.hamcrest.Matchers.equalTo("JUNIT_TEST_TOKEN"));

        String err = exec.getError();
        assertNotNull("Standard error should not be null", err);
        // In normal operation echo does not write to stderr.
        assertTrue("Standard error should be empty or whitespace only", err.trim().isEmpty());
    }
}

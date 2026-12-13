package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Executor_exec_4_SBDUTest {

    @Test
    public void testExec() {
        // Arrange: a simple command that works on Unix-like systems.
        // Using the POSIX shell ensures the test runs on most CI environments.
        String[] cmd = {"sh", "-c", "echo hello"};
        String[] env = null; // inherit current environment

        Executor exec = new Executor();

        // Act: execute the command
        int exitCode = exec.exec(cmd, env);

        // Assert: exit code should be 0 (success)
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The Executor stores the standard output and error streams.
        String out = exec.getOut();
        String err = exec.getError();

        // The output should contain the word "hello" followed by a newline.
        assertThat("Standard output should contain 'hello'", out, containsString("hello"));

        // There should be no error output.
        assertThat("Standard error should be empty", err, isEmptyOrNullString());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_getOut_8_SDUTest {

    @Test
    public void testGetOut() {
        Executor exec = new Executor();

        // Before any command is run, getOut() should return null
        assertNull("Expected getOut() to be null before any exec()", exec.getOut());

        // Choose a command that prints a known string on both Windows and Unix-like systems
        String[] command;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd /c echo hello
            command = new String[]{"cmd", "/c", "echo", "hello"};
        } else {
            // Unix/Linux/macOS: use sh -c echo hello
            command = new String[]{"sh", "-c", "echo hello"};
        }

        // Execute the command and verify it succeeded
        int exitCode = exec.exec(command);
        assertEquals("Command should exit with code 0", 0, exitCode);

        // After execution, getOut() should contain the printed text
        String out = exec.getOut();
        assertNotNull("Expected getOut() to be non‑null after exec()", out);

        // The echo command adds a newline; trim to compare the core content
        assertThat("Output should match the expected string",
                out.trim(), Matchers.equalTo("hello"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_exec_1_SDUTest {

    @Test
    public void testExec() {
        // Choose a command that works on both Windows and Unix-like systems.
        String command;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use the built‑in cmd.exe to echo a string.
            command = "cmd /c echo HelloWorld";
        } else {
            // Unix/Linux/macOS: use the standard echo command.
            command = "echo HelloWorld";
        }

        Executor executor = new Executor();
        int exitCode = executor.exec(command);

        // The command should complete successfully (exit code 0).
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The standard output should contain the echoed text.
        String out = executor.getOut();
        assertNotNull("Standard output should not be null", out);
        assertThat(out.trim(), Matchers.containsString("HelloWorld"));
    }
}

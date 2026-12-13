package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_SUTest {

    @Test
    public void testGetOut() {
        Executor exec = new Executor();

        // Choose a command that works on both Unix-like and Windows platforms.
        String[] cmd;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd.exe to run the built‑in echo command.
            cmd = new String[]{"cmd", "/c", "echo", "HelloWorld"};
        } else {
            // Unix/Linux/macOS: use the external /bin/echo program.
            cmd = new String[]{"/bin/echo", "HelloWorld"};
        }

        // Execute the command and capture the exit code.
        int exitCode = exec.exec(cmd);

        // Retrieve the standard output.
        String out = exec.getOut();

        // Verify the command succeeded and the output is as expected.
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertNotNull("Output should not be null", out);
        assertEquals("Output should match the echoed string",
                     "HelloWorld", out.trim());
    }
}

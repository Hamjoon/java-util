package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_SBTest {

    @Test
    public void testGetOut() throws Exception {
        // Arrange – create the executor and a platform‑independent command that writes "hello" to stdout
        Executor executor = new Executor();
        String command;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows needs to be run through cmd.exe
            command = "cmd /c echo hello";
        } else {
            // Unix‑like shells understand plain echo
            command = "echo hello";
        }

        // Act – execute the command
        int exitCode = executor.exec(command);

        // Assert – the process should succeed and getOut() must contain the expected text
        assertEquals("Process should exit with code 0", 0, exitCode);
        // getOut() typically ends with a line‑separator; trim() removes it for comparison
        String actualOut = executor.getOut().trim();
        assertEquals("Executor should capture standard output correctly", "hello", actualOut);
    }
}

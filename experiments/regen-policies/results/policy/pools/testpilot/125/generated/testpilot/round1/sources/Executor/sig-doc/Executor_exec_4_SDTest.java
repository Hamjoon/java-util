package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---------- Successful execution ----------
        String[] successCmd;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            successCmd = new String[]{"cmd", "/c", "exit", "0"};
        } else {
            // Unix/Linux/macOS: use the built‑in true command (exit code 0)
            successCmd = new String[]{"true"};
        }

        int successResult = executor.exec(successCmd, null);
        assertEquals("Executor should return 0 for a successful command", 0, successResult);

        // ---------- Failure to start process ----------
        // Use a command that does not exist; this should cause an IOException inside exec()
        // and the method is documented to return -1 in that case.
        String[] failureCmd = new String[]{"nonexistent_command_which_is_unlikely_to_exist"};
        int failureResult = executor.exec(failureCmd, null);
        assertEquals("Executor should return -1 when the command cannot be started", -1, failureResult);
    }
}

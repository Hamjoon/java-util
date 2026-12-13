package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_STest {

    @Test
    public void testExec() {
        // Choose a command that exits with status 0 on any platform.
        String os = System.getProperty("os.name").toLowerCase();
        Executor executor = new Executor();
        int result;

        if (os.contains("win")) {
            // Windows: use cmd /c exit 0 – pass each token separately so Runtime.exec can locate the executable.
            result = executor.exec(new String[] { "cmd", "/c", "exit", "0" });
        } else {
            // Unix/Linux/macOS: use sh -c 'exit 0' – also pass each token separately.
            result = executor.exec(new String[] { "sh", "-c", "exit 0" });
        }

        // The exec method should return the exit code of the process.
        assertEquals("The command should exit with status 0", 0, result);
    }
}

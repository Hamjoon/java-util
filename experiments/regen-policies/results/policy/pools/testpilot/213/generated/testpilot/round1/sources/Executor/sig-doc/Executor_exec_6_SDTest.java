package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Determine platform‑specific commands for a successful exit (0) and a failing exit (1)
        String os = System.getProperty("os.name").toLowerCase();
        String[] successCmd;
        String[] failCmd;
        if (os.contains("win")) {
            // Windows: use cmd /c exit <code>
            successCmd = new String[]{"cmd", "/c", "exit", "0"};
            failCmd    = new String[]{"cmd", "/c", "exit", "1"};
        } else {
            // Unix‑like: use sh -c 'exit <code>'
            successCmd = new String[]{"sh", "-c", "exit 0"};
            failCmd    = new String[]{"sh", "-c", "exit 1"};
        }

        // 1️⃣ Successful command – should return 0
        int success = executor.exec(successCmd, null, null);
        assertThat("Successful command should return 0", success, Matchers.is(0));

        // 2️⃣ Command that exits with a non‑zero status – should return that status (not -1)
        int failure = executor.exec(failCmd, null, null);
        assertThat("Non‑zero exit should not be -1", failure, Matchers.not(Matchers.is(-1)));
        assertThat("Non‑zero exit should be the exact exit code", failure, Matchers.is(1));

        // 3️⃣ Non‑existent executable – should return -1 indicating an error starting the process
        String[] nonexistent = new String[]{"this_program_does_not_exist_12345"};
        int error = executor.exec(nonexistent, null, null);
        assertThat("Non‑existent command should return -1", error, Matchers.is(-1));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_STest {

    @Test
    public void testExec() {
        // The command chosen should be available on any system that has a JRE.
        // "java -version" prints the version to stderr and exits with status 0.
        // If for some reason the command cannot be executed, the test will fail,
        // indicating a problem with the Executor implementation or the test environment.
        Executor executor = new Executor();
        String[] cmd = {"java", "-version"};
        int exitCode = executor.exec(cmd);
        assertEquals("Executor should return 0 for a successful command execution", 0, exitCode);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_STest {

    @Test
    public void testExec() throws Exception {
        Executor executor = new Executor();

        // Use a command that is expected to be present on any machine that can run the tests.
        // \"java -version\" prints the Java version and exits with status 0 when Java is installed.
        String command = "java -version";

        int exitCode = executor.exec(command);

        assertEquals("Executor.exec should return 0 for a successful command", 0, exitCode);
    }
}

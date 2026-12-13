package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SUTest {

    @Test
    public void testExec() throws Exception {
        // Arrange: create an Executor instance and define an environment variable
        Executor executor = new Executor();
        String[] env = {"MYVAR=foobar"};

        // Act: run a shell that prints the environment variable.
        // The command works on POSIX‑compatible systems (Linux, macOS, etc.).
        // It prints the value of MYVAR followed by a newline.
        int exitCode = executor.exec("sh -c \"echo $MYVAR\"", env);

        // Assert: the process should exit with code 0 (success)
        assertEquals("Process should exit with code 0", 0, exitCode);

        // The standard output should contain exactly the value we set.
        String out = executor.getOut();
        assertNotNull("Standard output should not be null", out);
        assertEquals("Standard output should contain the env variable value",
                     "foobar", out.trim());

        // There should be no error output for this simple command.
        String err = executor.getError();
        assertNotNull("Error output should not be null", err);
        assertTrue("Error output should be empty", err.trim().isEmpty());
    }
}

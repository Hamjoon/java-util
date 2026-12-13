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

        // Build a command that works on the current platform.
        // On Unix‑like systems we use: sh -c "echo $MYVAR"
        // On Windows we use: cmd.exe /c echo %MYVAR%
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows command interpreter
            command = "cmd.exe /c echo %MYVAR%";
        } else {
            // POSIX‑compatible shells
            command = "sh -c \"echo $MYVAR\"";
        }

        // Act: run the command with the supplied environment.
        int exitCode = executor.exec(command, env);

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

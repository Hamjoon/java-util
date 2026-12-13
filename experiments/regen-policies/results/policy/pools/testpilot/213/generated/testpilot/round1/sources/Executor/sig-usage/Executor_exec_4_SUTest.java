package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;

public class Executor_exec_4_SUTest {

    @Test
    public void testExec() {
        // This test relies on a POSIX‑compatible shell (sh) and the 'echo' command.
        // Skip it on Windows platforms where these utilities are not guaranteed to exist.
        Assume.assumeTrue(!System.getProperty("os.name").toLowerCase().contains("win"));

        Executor exec = new Executor();

        // -----------------------------------------------------------------
        // 1) Simple command without environment variables
        // -----------------------------------------------------------------
        String[] simpleCmd = {"echo", "hello"};
        int exitCodeSimple = exec.exec(simpleCmd, null);
        assertEquals("Exit code for simple echo should be 0", 0, exitCodeSimple);
        String simpleOut = exec.getOut().trim();
        assertEquals("Output of simple echo should be 'hello'", "hello", simpleOut);
        assertTrue("Error stream should be empty for simple echo", exec.getError().isEmpty());

        // -----------------------------------------------------------------
        // 2) Command with custom environment variable
        // -----------------------------------------------------------------
        String[] env = {"FOO=bar"};
        // Use a shell to expand the environment variable
        String[] envCmd = {"sh", "-c", "echo $FOO"};
        int exitCodeEnv = exec.exec(envCmd, env);
        assertEquals("Exit code for env echo should be 0", 0, exitCodeEnv);
        String envOut = exec.getOut().trim();
        assertEquals("Output should reflect the injected environment variable", "bar", envOut);
        assertTrue("Error stream should be empty for env echo", exec.getError().isEmpty());
    }
}

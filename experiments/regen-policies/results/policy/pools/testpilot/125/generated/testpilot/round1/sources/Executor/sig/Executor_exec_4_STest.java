package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 */
public class Executor_exec_4_STest {

    @Test
    public void testExec() throws Exception {
        // Arrange: a command that is guaranteed to exist on any JDK installation.
        // "java -version" prints the version information and exits with status 0.
        String[] cmd = {"java", "-version"};
        String[] env = null; // inherit the current environment

        // Act: invoke the method under test.
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, env);

        // Assert: the process should complete successfully (exit code 0).
        assertThat("Executor should return a zero exit code for a successful command",
                exitCode, Matchers.is(0));
    }
}

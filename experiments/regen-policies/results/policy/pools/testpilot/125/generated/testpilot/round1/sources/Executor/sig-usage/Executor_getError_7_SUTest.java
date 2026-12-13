package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#getError()}.
 */
public class Executor_getError_7_SUTest {

    @Test
    public void testGetError() {
        // The command "java -version" writes its version information to the standard error stream.
        // This makes it a reliable cross‑platform way to generate stderr output without relying on shell built‑ins.
        Executor exec = new Executor();
        int exitCode = exec.exec("java -version");

        // The command should complete (exit code 0 on most JDKs, but we don't assert on it).
        // What we care about is that the error stream contains the version information.
        String errorOutput = exec.getError();

        // Verify that getError() never returns null.
        assertNotNull("Executor#getError() returned null", errorOutput);

        // Verify that the error output is not empty – java -version always writes to stderr.
        assertFalse("Executor#getError() should contain data for 'java -version'", errorOutput.isEmpty());

        // Optionally, check that the output looks like a Java version string.
        // The exact format varies between JDK vendors, so we use a permissive matcher.
        assertThat(errorOutput, Matchers.anyOf(
                Matchers.containsString("java version"),
                Matchers.containsString("openjdk version"),
                Matchers.containsString("jdk version")
        ));
    }
}

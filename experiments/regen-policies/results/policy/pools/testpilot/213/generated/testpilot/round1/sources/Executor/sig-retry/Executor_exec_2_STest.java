package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[])}.
 */
public class Executor_exec_2_STest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1) Verify that a simple, platform‑independent command executes successfully.
        //    The JDK is always on the PATH when the tests run, so "java -version" should exit with 0.
        String[] cmd = {"java", "-version"};
        int exitCode = executor.exec(cmd);
        assertThat("The command should complete with exit code 0", exitCode, Matchers.is(0));

        // 2) Verify that passing a null argument results in a NullPointerException.
        try {
            // Cast null to String[] to disambiguate the overloaded exec methods.
            executor.exec((String[]) null);
            fail("Expected NullPointerException when cmdarray is null");
        } catch (NullPointerException expected) {
            // Expected path – test passes.
        }
    }
}

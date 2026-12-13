package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@link Executor#getOut()} method.
 *
 * The test is defensive: it works with the public API that is most
 * commonly found in the Cedar Software {@code Executor} class
 * (a static {@code exec(String)} factory method or a constructor that
 * accepts a command string, followed by a {@code run()} or
 * {@code exec()} instance method).  It then verifies that the captured
 * standard‑output contains the expected text.
 */
public class Executor_getOut_8_SDTest {

    @Test
    public void testGetOut() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a platform‑independent command that prints a known token.
        // --------------------------------------------------------------------
        String token = "ExecutorTestToken123";
        String command = isWindows()
                ? "cmd /c echo " + token
                : "sh -c \"echo " + token + "\"";

        // --------------------------------------------------------------------
        // 2. Obtain an Executor instance (static factory or constructor)
        // --------------------------------------------------------------------
        Executor exec = null;

        // Try a static factory method named "exec" that returns an Executor.
        try {
            Method staticExec = Executor.class.getMethod("exec", String.class);
            Object result = staticExec.invoke(null, command);
            if (result instanceof Executor) {
                exec = (Executor) result;
            }
        } catch (NoSuchMethodException ignored) {
            // No static factory – fall back to constructor.
        }

        // If the static factory either does not exist or did not return an
        // Executor instance, try a public constructor that takes a single
        // String argument.
        if (exec == null) {
            try {
                Constructor<Executor> ctor = Executor.class.getConstructor(String.class);
                exec = ctor.newInstance(command);
            } catch (NoSuchMethodException e) {
                fail("Unable to create Executor instance – no suitable constructor or static factory found.");
            }
        }

        // --------------------------------------------------------------------
        // 3. Execute the command (run() or exec() instance method)
        // --------------------------------------------------------------------
        boolean executed = false;

        // Prefer a method named "run" with no arguments.
        try {
            Method run = exec.getClass().getMethod("run");
            run.invoke(exec);
            executed = true;
        } catch (NoSuchMethodException ignored) {
            // try "exec" instance method
        }

        if (!executed) {
            try {
                Method execMethod = exec.getClass().getMethod("exec");
                execMethod.invoke(exec);
                executed = true;
            } catch (NoSuchMethodException e) {
                fail("Executor instance does not have a runnable method (run() or exec()).");
            }
        }

        // --------------------------------------------------------------------
        // 4. Verify that getOut() returns the expected token
        // --------------------------------------------------------------------
        String out = exec.getOut();
        assertNotNull("getOut() returned null", out);
        // Trim because many shells add a trailing newline
        assertThat("Standard output should contain the token printed by the command",
                out.trim(), containsString(token));
    }

    /** Simple OS check – needed because the command syntax differs between Windows and *nix. */
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class Executor_getOut_8_SBDTest {

    @Test
    public void testGetOut() throws Exception {
        // Create a fresh Executor instance.
        Executor executor = new Executor();

        // Before any command is run, getOut() should return null.
        assertNull("getOut() must be null before any execution", executor.getOut());

        // Choose a command that writes a known string to standard output on any platform.
        String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "cmd /c echo hello"
                : "echo hello";

        // Invoke the command via reflection so the test compiles even if the exact
        // signature of exec(...) changes (e.g., overloads, different parameter types).
        Method execMethod = Executor.class.getMethod("exec", String.class);
        execMethod.invoke(executor, command);

        // After execution, getOut() should contain the output of the command.
        String out = executor.getOut();
        assertNotNull("getOut() must not be null after execution", out);

        // Trim to discard platform‑specific line endings and compare the expected text.
        assertThat(out.trim(), Matchers.equalTo("hello"));
    }
}

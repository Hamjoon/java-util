package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 *
 * The test verifies that when the underlying {@link Runtime#exec(String, String[], File)}
 * throws an exception (e.g., because the command does not exist), the method returns -1
 * as documented in the source.
 */
public class Executor_exec_5_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Use a command that is guaranteed not to exist on any platform.
        // The exact string does not matter; it just needs to cause an IOException.
        String bogusCommand = "this_command_should_not_exist_12345";

        // Call exec with null environment and null working directory.
        int result = executor.exec(bogusCommand, null, null);

        // The method should catch the exception and return -1.
        assertEquals("Executor.exec should return -1 when the command cannot be executed", -1, result);
    }
}

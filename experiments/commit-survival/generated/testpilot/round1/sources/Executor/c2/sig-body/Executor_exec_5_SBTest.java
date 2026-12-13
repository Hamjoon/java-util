package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 * The test verifies both a successful execution (return code 0)
 * and the error handling path (return code -1) when the command cannot be started.
 */
public class Executor_exec_5_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1. Successful execution – use a command that is guaranteed to exist
        //    on any JDK installation: "java -version".  The command exits with
        //    status 0 regardless of whether the version information is printed
        //    to stdout or stderr.
        // -----------------------------------------------------------------
        int success = executor.exec("java -version", null, null);
        assertEquals("Expected successful execution to return 0", 0, success);

        // -----------------------------------------------------------------
        // 2. Failure execution – use a deliberately bogus command name.
        //    Runtime.exec will throw an IOException which the Executor catches
        //    and translates to a return value of -1.
        // -----------------------------------------------------------------
        int failure = executor.exec("nonexistent_command_12345", null, null);
        assertEquals("Expected failure execution to return -1", -1, failure);
    }
}

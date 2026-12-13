package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1) Successful execution – the command should exist on any JDK.
        //    "java -version" prints the version and exits with status 0.
        // -----------------------------------------------------------------
        int success = executor.exec(new String[] { "java", "-version" }, null, null);
        assertThat("The exec method should return 0 for a successful command", success, Matchers.is(0));

        // -----------------------------------------------------------------
        // 2) Failure execution – an obviously invalid command should cause
        //    the Executor to return -1 (as documented in the Javadoc).
        // -----------------------------------------------------------------
        int failure = executor.exec(new String[] { "nonexistentcommand12345" }, null, null);
        assertThat("The exec method should return -1 when the command cannot be started", failure, Matchers.is(-1));
    }
}

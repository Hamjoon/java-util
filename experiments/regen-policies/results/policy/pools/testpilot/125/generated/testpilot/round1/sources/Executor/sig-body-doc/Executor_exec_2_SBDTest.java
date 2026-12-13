package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[])}.
 */
public class Executor_exec_2_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- Valid command -------------------------------------------------
        // The 'java -version' command is expected to exist on any JDK/JRE used to run the tests.
        // It should exit with status 0.
        String[] validCmd = {"java", "-version"};
        int validResult = executor.exec(validCmd);
        assertThat("Executing a valid command should return 0 (success)", validResult, Matchers.is(0));

        // ---- Invalid command ------------------------------------------------
        // Use a deliberately bogus command name; Runtime.exec will throw an IOException,
        // which the Executor implementation catches and translates to -1.
        String[] invalidCmd = {"nonexistentcommand12345"};
        int invalidResult = executor.exec(invalidCmd);
        assertThat("Executing an invalid command should return -1 (error)", invalidResult, Matchers.is(-1));
    }
}

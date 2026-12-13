package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SBUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // Use a command that is guaranteed not to exist.
        // The Executor implementation catches the exception and returns -1.
        String[] bogusCommand = {"nonexistentcommand_xyz"};

        int exitCode = exec.exec(bogusCommand);

        // Verify that the method handled the error and returned the sentinel value.
        assertEquals("Executor should return -1 when the command cannot be executed", -1, exitCode);
    }
}

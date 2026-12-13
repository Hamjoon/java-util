package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import java.io.File;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExecutorTest
{
    private Executor executor;

    @Before
    public void setUp()
    {
        executor = new Executor();
    }

    /**
     * Verify that a simple command that writes to STDOUT works.
     * The command "java -version" is available on any system that can run this test.
     * It writes its version information to STDERR, leaving STDOUT empty.
     */
    @Test
    public void testExecStringSuccess()
    {
        int rc = executor.exec("java -version");
        assertThat(rc, is(0));
        // java -version prints to STDERR, so getError should contain the version string
        String err = executor.getError();
        assertNotNull(err);
        assertThat(err.toLowerCase(), containsString("java version"));
        // STDOUT should be empty or null
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty());
    }

    /**
     * Verify the array overload with the same command.
     */
    @Test
    public void testExecStringArraySuccess()
    {
        String[] cmd = {"java", "-version"};
        int rc = executor.exec(cmd);
        assertThat(rc, is(0));
        String err = executor.getError();
        assertNotNull(err);
        assertThat(err.toLowerCase(), containsString("java version"));
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty());
    }

    /**
     * Verify that providing a null environment array does not break the execution.
     */
    @Test
    public void testExecStringWithNullEnv()
    {
        int rc = executor.exec("java -version", null);
        assertThat(rc, is(0));
        assertThat(executor.getError().toLowerCase(), containsString("java version"));
    }

    /**
     * Verify that providing a null environment array with the array‑based overload works.
     */
    @Test
    public void testExecStringArrayWithNullEnv()
    {
        String[] cmd = {"java", "-version"};
        int rc = executor.exec(cmd, null);
        assertThat(rc, is(0));
        assertThat(executor.getError().toLowerCase(), containsString("java version"));
    }

    /**
     * Verify that providing a working directory (the current directory) does not affect execution.
     */
    @Test
    public void testExecStringWithEnvAndDir()
    {
        File dir = new File(System.getProperty("user.dir"));
        int rc = executor.exec("java -version", null, dir);
        assertThat(rc, is(0));
        assertThat(executor.getError().toLowerCase(), containsString("java version"));
    }

    /**
     * Verify that providing a working directory with the array overload works.
     */
    @Test
    public void testExecStringArrayWithEnvAndDir()
    {
        File dir = new File(System.getProperty("user.dir"));
        String[] cmd = {"java", "-version"};
        int rc = executor.exec(cmd, null, dir);
        assertThat(rc, is(0));
        assertThat(executor.getError().toLowerCase(), containsString("java version"));
    }

    /**
     * An invalid command should cause the executor to return -1 and leave the
     * output buffers untouched (null).
     */
    @Test
    public void testExecInvalidCommandReturnsMinusOne()
    {
        int rc = executor.exec("nonexistent_command_12345");
        assertThat(rc, is(-1));
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }

    /**
     * The same invalid scenario for the array overload.
     */
    @Test
    public void testExecInvalidArrayCommandReturnsMinusOne()
    {
        String[] cmd = {"nonexistent_command_12345"};
        int rc = executor.exec(cmd);
        assertThat(rc, is(-1));
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }

    /**
     * Verify the private cmdArrayToString helper produces the expected format.
     */
    @Test
    public void testCmdArrayToString()
    throws Exception
    {
        Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);
        String[] arr = {"java", "-version", "-Xmx64m"};
        String result = (String) m.invoke(executor, (Object) arr);
        // Expected: each element followed by a space, trailing space is acceptable.
        assertEquals("java -version -Xmx64m ", result);
    }

    /**
     * Verify that before any execution the getters return null.
     */
    @Test
    public void testGettersInitiallyNull()
    {
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }
}

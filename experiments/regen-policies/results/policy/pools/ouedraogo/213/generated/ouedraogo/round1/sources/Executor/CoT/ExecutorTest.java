package com.cedarsoftware.util;

import org.junit.Test;
import java.io.File;
import java.io.IOException;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link Executor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Listing of all public methods.</li>
 *   <li>Basic successful execution for each overload.</li>
 *   <li>Edge‑case handling (nulls, empty arrays, invalid commands, bad working directory, etc.).</li>
 *   <li>Verification that {@code getOut()} and {@code getError()} behave as documented.</li>
 * </ul>
 *
 * Note: Some tests choose the command to execute depending on the operating system
 * (Windows vs. Unix‑like) to keep the suite platform‑independent.
 */
public class ExecutorTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  List of public methods (signature only)                             */
    /* ---------------------------------------------------------------------- */
    // public int exec(String command)
    // public int exec(String[] cmdarray)
    // public int exec(String command, String[] envp)
    // public int exec(String[] cmdarray, String[] envp)
    // public int exec(String command, String[] envp, File dir)
    // public int exec(String[] cmdarray, String[] envp, File dir)
    // public String getError()
    // public String getOut()

    /* ---------------------------------------------------------------------- */
    /* Helper to pick a simple command that works on the current platform.   */
    /* ---------------------------------------------------------------------- */
    private String[] getEchoCommand(String message) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd /c echo <msg>
            return new String[]{"cmd", "/c", "echo", message};
        } else {
            // Unix/Linux/macOS: use /bin/sh -c echo <msg>
            return new String[]{"/bin/sh", "-c", "echo " + message};
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Basic successful execution tests for each overload                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExecString_success() throws IOException, InterruptedException {
        Executor exec = new Executor();
        String cmd = getEchoCommand("hello").length == 1 ?
                getEchoCommand("hello")[0] : // not expected, but fallback
                String.join(" ", getEchoCommand("hello"));
        int rc = exec.exec(cmd);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull("stdout should not be null after successful exec", exec.getOut());
        // The echo command prints a line ending with a newline; trim to compare.
        assertEquals("hello", exec.getOut().trim());
    }

    @Test
    public void testExecStringArray_success() {
        Executor exec = new Executor();
        String[] cmd = getEchoCommand("world");
        int rc = exec.exec(cmd);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull("stdout should not be null after successful exec", exec.getOut());
        assertEquals("world", exec.getOut().trim());
    }

    @Test
    public void testExecStringWithEnv_success() {
        Executor exec = new Executor();
        String[] env = new String[]{"MY_VAR=JUnitTest"};
        // Use the same echo command; the environment variable is not used but we test the overload.
        String cmd = getEchoCommand("envtest").length == 1 ?
                getEchoCommand("envtest")[0] :
                String.join(" ", getEchoCommand("envtest"));
        int rc = exec.exec(cmd, env);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull(exec.getOut());
        assertEquals("envtest", exec.getOut().trim());
    }

    @Test
    public void testExecStringArrayWithEnv_success() {
        Executor exec = new Executor();
        String[] env = new String[]{"MY_VAR=JUnitTest"};
        String[] cmd = getEchoCommand("arrayEnv");
        int rc = exec.exec(cmd, env);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull(exec.getOut());
        assertEquals("arrayEnv", exec.getOut().trim());
    }

    @Test
    public void testExecStringWithEnvAndDir_success() {
        Executor exec = new Executor();
        String[] env = null; // inherit current environment
        File dir = null; // inherit current working directory
        String cmd = getEchoCommand("dirTest").length == 1 ?
                getEchoCommand("dirTest")[0] :
                String.join(" ", getEchoCommand("dirTest"));
        int rc = exec.exec(cmd, env, dir);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull(exec.getOut());
        assertEquals("dirTest", exec.getOut().trim());
    }

    @Test
    public void testExecStringArrayWithEnvAndDir_success() {
        Executor exec = new Executor();
        String[] env = null;
        File dir = null;
        String[] cmd = getEchoCommand("arrayDir");
        int rc = exec.exec(cmd, env, dir);
        assertTrue("Process should exit with 0 or positive code", rc >= 0);
        assertNotNull(exec.getOut());
        assertEquals("arrayDir", exec.getOut().trim());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case & exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExecString_nullCommand_returnsMinusOne() {
        Executor exec = new Executor();
        int rc = exec.exec((String) null);
        assertEquals("Null command should result in -1", -1, rc);
        // No execution performed – getOut / getError stay null
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecStringArray_emptyArray_returnsMinusOne() {
        Executor exec = new Executor();
        int rc = exec.exec(new String[]{});
        assertEquals("Empty command array should return -1", -1, rc);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecStringArray_arrayWithNullElement_returnsMinusOne() {
        Executor exec = new Executor();
        int rc = exec.exec(new String[]{null});
        assertEquals("Array containing null should return -1", -1, rc);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecString_invalidCommand_returnsMinusOne() {
        Executor exec = new Executor();
        int rc = exec.exec("thisCommandDoesNotExist12345");
        assertEquals("Invalid command should return -1", -1, rc);
    }

    @Test
    public void testExecStringArray_invalidCommand_returnsMinusOne() {
        Executor exec = new Executor();
        int rc = exec.exec(new String[]{"invalidCommandXYZ"});
        assertEquals("Invalid command array should return -1", -1, rc);
    }

    @Test
    public void testExecStringWithBadEnv_returnsMinusOneOrNonZero() {
        Executor exec = new Executor();
        String[] badEnv = new String[]{"BAD_ENV"}; // missing '='
        String cmd = getEchoCommand("badEnv").length == 1 ?
                getEchoCommand("badEnv")[0] :
                String.join(" ", getEchoCommand("badEnv"));
        int rc = exec.exec(cmd, badEnv);
        // The OS may still run the command; we only assert that we do not get an exception.
        assertTrue("Return code should be >= -1", rc >= -1);
    }

    @Test
    public void testExecStringArrayWithBadEnv_returnsMinusOneOrNonZero() {
        Executor exec = new Executor();
        String[] badEnv = new String[]{"BAD_ENV"};
        String[] cmd = getEchoCommand("badArrayEnv");
        int rc = exec.exec(cmd, badEnv);
        assertTrue("Return code should be >= -1", rc >= -1);
    }

    @Test
    public void testExecStringWithNonExistentDirectory_returnsMinusOne() throws IOException {
        Executor exec = new Executor();
        File bogusDir = new File("nonexistentDirForExecutorTest");
        // Ensure the directory really does not exist
        if (bogusDir.exists()) {
            // If by any chance it exists, delete it (it should be a file, not a directory)
            bogusDir.delete();
        }
        String cmd = getEchoCommand("dirFail").length == 1 ?
                getEchoCommand("dirFail")[0] :
                String.join(" ", getEchoCommand("dirFail"));
        int rc = exec.exec(cmd, null, bogusDir);
        assertEquals("Execution with non‑existent dir should return -1", -1, rc);
    }

    @Test
    public void testGetters_beforeExecution_areNull() {
        Executor exec = new Executor();
        assertNull("getOut() should be null before any exec()", exec.getOut());
        assertNull("getError() should be null before any exec()", exec.getError());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Reflection test for the private helper (optional, demonstrates   */
    /*     that the method formats the array as expected)                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCmdArrayToString_reflection() throws Exception {
        Executor exec = new Executor();
        java.lang.reflect.Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(exec, (Object) new String[]{"a", "b", "c"});
        assertEquals("a b c ", result);
    }
}

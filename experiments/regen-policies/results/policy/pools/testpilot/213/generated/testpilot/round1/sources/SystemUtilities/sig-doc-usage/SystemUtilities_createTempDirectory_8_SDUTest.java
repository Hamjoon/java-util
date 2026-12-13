package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Test class for {@link SystemUtilities#createTempDirectory(String)}.
 */
public class SystemUtilities_createTempDirectory_8_SDUTest {

    @Test
    public void testCreateTempDirectory() throws IOException {
        // Create the first temporary directory with a known prefix
        File dir1 = SystemUtilities.createTempDirectory("prefix-");
        assertNotNull("Returned directory should not be null", dir1);
        assertTrue("Directory should exist on the filesystem", dir1.exists());
        assertTrue("Returned File should be a directory", dir1.isDirectory());
        assertTrue("Directory name should start with the supplied prefix",
                dir1.getName().startsWith("prefix-"));
        assertEquals("Directory should be empty initially", 0, dir1.list().length);

        // Create a second temporary directory with the same prefix and ensure it is distinct
        File dir2 = SystemUtilities.createTempDirectory("prefix-");
        assertNotNull("Second returned directory should not be null", dir2);
        assertTrue("Second directory should exist on the filesystem", dir2.exists());
        assertTrue("Second returned File should be a directory", dir2.isDirectory());
        assertTrue("Second directory name should start with the supplied prefix",
                dir2.getName().startsWith("prefix-"));
        assertEquals("Second directory should be empty initially", 0, dir2.list().length);

        // The two directories must be different objects and have different absolute paths
        assertNotSame("The two directory objects should be different", dir1, dir2);
        assertNotEquals("The two directories should have different absolute paths",
                dir1.getAbsolutePath(), dir2.getAbsolutePath());

        // Clean up explicitly (deleteOnExit is also registered by the method)
        // This ensures the test does not leave stray files if the JVM does not terminate normally.
        assertTrue("Cleanup of first directory should succeed", dir1.delete());
        assertTrue("Cleanup of second directory should succeed", dir2.delete());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsString_13_SBDUTest {

    @Test
    public void testLoadResourceAsString() {
        // The MANIFEST.MF file is present in most Java classpaths and is a plain‑text file.
        // Load it using the method under test.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");

        // Verify that the content was read and is not empty.
        assertNotNull("The loaded manifest should not be null", manifest);
        assertFalse("The loaded manifest should not be empty", manifest.isEmpty());

        // The manifest file normally contains the attribute "Manifest-Version".
        // Check that this expected token appears in the loaded string.
        assertTrue("The manifest content should contain 'Manifest-Version'",
                manifest.contains("Manifest-Version"));
    }
}

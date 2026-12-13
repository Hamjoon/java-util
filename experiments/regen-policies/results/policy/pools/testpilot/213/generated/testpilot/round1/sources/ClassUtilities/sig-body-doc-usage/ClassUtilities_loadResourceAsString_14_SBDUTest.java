package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsString_14_SBDUTest {

    @Test
    public void testLoadResourceAsString() {
        // The MANIFEST.MF file is present in virtually every JAR on the classpath,
        // including the test's own classpath. It is a plain‑text file, making it
        // ideal for verifying that loadResourceAsString correctly reads and decodes
        // the resource content.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");

        // The method should never return null for an existing resource.
        assertNotNull("The manifest content should not be null", manifest);

        // The manifest file always contains the header "Manifest-Version".
        assertTrue("The manifest content should contain the expected header",
                manifest.contains("Manifest-Version"));
    }
}

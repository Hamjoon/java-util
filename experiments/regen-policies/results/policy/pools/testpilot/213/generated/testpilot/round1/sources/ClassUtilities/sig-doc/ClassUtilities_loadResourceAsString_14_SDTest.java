package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsString_14_SDTest {

    @Test
    public void testLoadResourceAsString() {
        // Load a well‑known resource that is always present in a Java JAR.
        // META-INF/MANIFEST.MF is packaged with every JAR and contains the line "Manifest-Version".
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");

        // Verify that the method returned a non‑null, non‑empty string.
        assertNotNull("The manifest content should not be null", manifest);
        assertFalse("The manifest content should not be empty", manifest.isEmpty());

        // Verify that the content looks like a manifest file.
        assertTrue("The manifest should contain the 'Manifest-Version' header",
                manifest.contains("Manifest-Version"));
    }
}

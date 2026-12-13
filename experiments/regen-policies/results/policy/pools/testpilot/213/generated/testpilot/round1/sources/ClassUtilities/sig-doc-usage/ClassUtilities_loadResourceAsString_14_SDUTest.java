package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_14_SDUTest {

    @Test
    public void testLoadResourceAsString() {
        // ----- Positive case -------------------------------------------------
        // The MANIFEST.MF file is packaged with every JAR and is a plain‑text file.
        // It should be reachable via the context class loader.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest content should not be null", manifest);
        // Verify that we actually read a manifest by checking for a known header.
        assertThat("The manifest should contain the standard header",
                manifest, Matchers.containsString("Manifest-Version"));

        // ----- Negative case -------------------------------------------------
        // Attempt to load a resource that does not exist. The utility is expected
        // to throw an IllegalArgumentException (or a RuntimeException) in this
        // situation. The exact exception type is not part of the public contract,
        // so we accept any RuntimeException.
        try {
            ClassUtilities.loadResourceAsString("nonexistent_resource_12345.txt");
            fail("Expected an exception when loading a non‑existent resource");
        } catch (RuntimeException e) {
            // Expected path – the exception indicates the resource could not be found.
            // Optionally, verify the message mentions the missing resource.
            assertTrue("Exception message should mention the missing resource",
                    e.getMessage() != null && e.getMessage().contains("nonexistent_resource_12345.txt"));
        }
    }
}

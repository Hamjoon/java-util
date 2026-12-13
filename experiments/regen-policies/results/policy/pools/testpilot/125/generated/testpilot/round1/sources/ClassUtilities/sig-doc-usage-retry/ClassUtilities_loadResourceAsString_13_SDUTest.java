package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_13_SDUTest {

    @Test
    public void testLoadResourceAsString() {
        // 1. Load a known resource that is always present on the classpath.
        //    META-INF/MANIFEST.MF is part of every JAR (including the test JAR) and contains the line
        //    "Manifest-Version".  The method should return a non‑null, non‑empty string containing that text.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("Manifest should be found", manifest);
        assertThat("Manifest content should contain the version header",
                manifest, Matchers.containsString("Manifest-Version"));

        // 2. Attempt to load a resource that does not exist.
        //    The contract of loadResourceAsString is to throw IllegalArgumentException when the resource cannot be located.
        assertThrows("Missing resource should cause IllegalArgumentException",
                IllegalArgumentException.class,
                () -> ClassUtilities.loadResourceAsString("nonexistent_resource_12345.xyz"));
    }
}

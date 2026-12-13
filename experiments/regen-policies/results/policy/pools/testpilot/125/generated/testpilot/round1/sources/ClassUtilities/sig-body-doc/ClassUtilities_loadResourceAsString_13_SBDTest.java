package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_13_SBDTest {

    @Test
    public void testLoadResourceAsString() throws Exception {
        // Use a resource that is guaranteed to be present on the classpath.
        final String resourceName = "META-INF/MANIFEST.MF";

        // Load the resource via the method under test.
        String actual = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull("Returned string should not be null", actual);
        assertFalse("Returned string should not be empty", actual.isEmpty());

        // Load the same resource using the standard ClassLoader for a ground‑truth comparison.
        InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(resourceName);
        assertNotNull("Standard ClassLoader should locate the resource", is);
        String expected;
        try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
            scanner.useDelimiter("\\A"); // Match the beginning of the input
            expected = scanner.hasNext() ? scanner.next() : "";
        }

        // Verify that both approaches yield identical content.
        assertEquals("Content loaded by ClassUtilities should match the standard loading", expected, actual);

        // Spot‑check that the manifest contains a typical entry.
        assertThat("Manifest should contain the standard Manifest-Version header", actual,
                Matchers.containsString("Manifest-Version"));
    }
}

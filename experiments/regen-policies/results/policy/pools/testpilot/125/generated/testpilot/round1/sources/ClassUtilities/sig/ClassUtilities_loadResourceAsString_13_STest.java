// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.ClassUtilities
// public static String loadResourceAsString(String resourceName)
public class ClassUtilities_loadResourceAsString_13_STest {

    @Test
    public void testLoadResourceAsString() {
        // Positive test – load a known resource that is always present in the classpath.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest should not be null", manifest);
        assertThat("The manifest should contain the standard header", manifest,
                Matchers.containsString("Manifest-Version"));

        // Negative test – request a resource that does not exist and verify that an exception is thrown.
        try {
            ClassUtilities.loadResourceAsString("nonexistent_resource_12345.txt");
            fail("Expected an exception when loading a non‑existent resource");
        } catch (Exception e) {
            // The exact exception type may vary (IllegalArgumentException, RuntimeException, etc.).
            // We only assert that an exception of a reasonable type is thrown.
            assertTrue("Exception should be an IllegalArgumentException or a RuntimeException",
                    e instanceof IllegalArgumentException || e instanceof RuntimeException);
        }
    }
}

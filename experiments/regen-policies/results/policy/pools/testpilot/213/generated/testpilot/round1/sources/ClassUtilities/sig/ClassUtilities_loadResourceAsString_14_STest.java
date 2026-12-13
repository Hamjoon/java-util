package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_14_STest {

    @Test
    public void testLoadResourceAsString() {
        // Positive case: load a well‑known resource that is packaged with the JAR.
        // META-INF/MANIFEST.MF is present in virtually every JAR and contains the string "Manifest-Version".
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest resource should be found and not return null.", manifest);
        assertThat("The manifest content should contain the standard header.", manifest,
                Matchers.containsString("Manifest-Version"));

        // Negative case: request a resource that does not exist.
        // The expected contract of loadResourceAsString is to return null when the resource cannot be located.
        String missing = ClassUtilities.loadResourceAsString("this/resource/does/not/exist.txt");
        assertNull("A non‑existent resource should result in a null return value.", missing);
    }
}

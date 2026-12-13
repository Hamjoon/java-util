package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_13_SUTest {

    @Test
    public void testLoadResourceAsString() {
        // Positive case: load a known class file that is guaranteed to be on the classpath.
        // The .class file is binary, but its constant pool contains the class name,
        // so the resulting string should contain the simple class name.
        String knownResource = "com/cedarsoftware/util/ClassUtilities.class";
        String content = ClassUtilities.loadResourceAsString(knownResource);
        assertNotNull("Content should not be null for an existing resource", content);
        assertThat("Content should contain the class name", content, Matchers.containsString("ClassUtilities"));

        // Negative case: request a resource that does not exist.
        String missingResource = "nonexistent/resource/does_not_exist.txt";
        String missingContent = ClassUtilities.loadResourceAsString(missingResource);
        assertNull("Content should be null for a missing resource", missingContent);
    }
}

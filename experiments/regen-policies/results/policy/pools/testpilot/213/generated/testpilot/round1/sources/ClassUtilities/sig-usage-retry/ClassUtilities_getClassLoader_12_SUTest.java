package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_12_SUTest {

    @Test
    public void testGetClassLoader() {
        // 1. When the anchor class is null the method should throw IllegalArgumentException.
        try {
            ClassUtilities.getClassLoader((Class<?>) null);
            fail("Expected IllegalArgumentException when anchor class is null");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes.
        }

        // 2. Bootstrap classes (e.g., java.lang.String) are loaded by the bootstrap loader,
        // which is represented as null.
        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        assertNull("Bootstrap class should have a null class loader", stringLoader);

        // 3. For a regular user‑defined class the returned loader should be the same as the
        // loader that loaded ClassUtilities.
        ClassLoader thisLoader = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SUTest.class);
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        assertSame("Class loader for a regular class should match ClassUtilities' loader", expected, thisLoader);
    }
}

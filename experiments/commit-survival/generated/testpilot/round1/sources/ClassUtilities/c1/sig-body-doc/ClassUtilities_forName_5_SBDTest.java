package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_5_SBDTest {

    @Test
    public void testForName() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 1. Valid class name should return the correct Class object
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", cl);
        assertNotNull("Expected non‑null result for java.lang.String", stringClass);
        assertEquals("Expected java.lang.String class", String.class, stringClass);

        // 2. Empty string should return null
        assertNull("Expected null for empty class name", ClassUtilities.forName("", cl));

        // 3. Null name should return null
        assertNull("Expected null for null class name", ClassUtilities.forName(null, cl));

        // 4. Non‑existent class should return null (no exception)
        assertNull("Expected null for unknown class name", ClassUtilities.forName("com.nonexistent.FooBar", cl));
    }
}

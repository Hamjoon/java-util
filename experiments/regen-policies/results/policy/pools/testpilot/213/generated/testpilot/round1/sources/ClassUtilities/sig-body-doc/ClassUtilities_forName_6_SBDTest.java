package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_6_SBDTest {

    @Test
    public void testForName() {
        // 1. Valid class name should return the correct Class object
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader());
        assertNotNull("Expected non‑null result for java.lang.String", stringClass);
        assertEquals("Returned class should be java.lang.String", String.class, stringClass);

        // 2. Empty string should return null (StringUtilities treats empty as null/blank)
        assertNull("Empty string should yield null", ClassUtilities.forName("", Thread.currentThread().getContextClassLoader()));

        // 3. Null name should also return null
        assertNull("Null name should yield null", ClassUtilities.forName(null, Thread.currentThread().getContextClassLoader()));

        // 4. Non‑existent class name should return null rather than throwing
        assertNull("Non‑existent class should yield null", ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", Thread.currentThread().getContextClassLoader()));
    }
}

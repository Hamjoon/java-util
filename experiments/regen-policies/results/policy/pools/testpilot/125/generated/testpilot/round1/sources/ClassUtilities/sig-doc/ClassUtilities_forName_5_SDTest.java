package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_5_SDTest {

    @Test
    public void testForName() {
        // Use the current thread's context class loader – the same one that
        // ClassUtilities.forName is expected to use when a non‑null loader is supplied.
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // 1. Positive case – a known class should be resolved correctly.
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", loader);
        assertNotNull("ClassUtilities.forName should locate java.util.ArrayList", arrayListClass);
        assertEquals("Returned class should be java.util.ArrayList", java.util.ArrayList.class, arrayListClass);

        // 2. Negative case – a non‑existent class name should result in null rather than an exception.
        Class<?> missingClass = ClassUtilities.forName("com.cedarsoftware.util.NonExistentClass", loader);
        assertNull("ClassUtilities.forName should return null for an unknown class name", missingClass);
    }
}
